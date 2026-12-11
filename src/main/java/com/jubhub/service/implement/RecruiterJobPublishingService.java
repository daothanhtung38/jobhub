package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.JobMapper;
import com.jubhub.model.dto.request.AdminJobDecisionRequest;
import com.jubhub.model.dto.request.JobLifecycleRequest;
import com.jubhub.model.dto.request.RecruiterJobCreateRequest;
import com.jubhub.model.dto.response.JobManagementResponse;
import com.jubhub.model.dto.response.JobStatisticsResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.CompanyRecruiter;
import com.jubhub.model.entity.Industry;
import com.jubhub.model.entity.Job;
import com.jubhub.model.enums.JobStatus;
import com.jubhub.respository.CompanyRecruiterRepository;
import com.jubhub.respository.CompanyRepository;
import com.jubhub.respository.IndustryRepository;
import com.jubhub.respository.JobApplicationRepository;
import com.jubhub.respository.JobRepository;
import com.jubhub.specification.JobSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecruiterJobPublishingService {
    private final CompanyRepository companies;
    private final CompanyRecruiterRepository memberships;
    private final IndustryRepository industries;
    private final JobRepository jobs;
    private final JobApplicationRepository applications;
    private final JobMapper jobMapper;

    @Transactional(readOnly = true)
    public List<Industry> industries() {
        return industries.findAll(Sort.by("name", "id"));
    }

    @Transactional
    public JobManagementResponse createDraft(UUID recruiterId, UUID companyId, RecruiterJobCreateRequest request) {
        Company company = lockPostingRights(recruiterId, companyId);
        Job job = Job.builder().company(company).build();
        applyContent(job, request);
        return toResponse(jobs.saveAndFlush(job), Instant.now());
    }

    @Transactional(readOnly = true)
    public PageResponse<JobManagementResponse> companyJobs(UUID recruiterId, UUID companyId, JobStatus status,
                                                          int page, int size) {
        requirePostingRights(recruiterId, companyId);
        Instant now = Instant.now();
        return list(JobSpecification.forCompany(companyId).and(JobSpecification.managementStatus(status, now)),
                now, page, size);
    }

    @Transactional(readOnly = true)
    public JobManagementResponse companyJob(UUID recruiterId, UUID companyId, UUID jobId) {
        requirePostingRights(recruiterId, companyId);
        return toResponse(findCompanyJob(companyId, jobId), Instant.now());
    }

    @Transactional
    public JobManagementResponse update(UUID recruiterId, UUID companyId, UUID jobId,
                                        RecruiterJobCreateRequest request) {
        Job job = lockCompanyJob(recruiterId, companyId, jobId);
        if (job.getStatus() == JobStatus.CLOSED) {
            throw conflict("Tin đã đóng tuyển dụng");
        }
        applyContent(job, request);
        // Nội dung mới phải qua kiểm duyệt trước khi được hiển thị.
        job.setStatus(JobStatus.DRAFT);
        job.setSubmittedAt(null);
        return flushResponse(job, Instant.now());
    }

    @Transactional
    public void deleteDraft(UUID recruiterId, UUID companyId, UUID jobId) {
        Job job = lockCompanyJob(recruiterId, companyId, jobId);
        if ((job.getStatus() != JobStatus.DRAFT && job.getStatus() != JobStatus.REJECTED)
                || job.getPublishedAt() != null || applications.existsByJob_Id(jobId)) {
            throw conflict("Chỉ xóa được bản nháp hoặc tin bị từ chối chưa từng công khai và chưa có hồ sơ ứng tuyển");
        }
        jobs.delete(job);
    }

    @Transactional
    public JobManagementResponse lifecycle(UUID recruiterId, UUID companyId, UUID jobId,
                                           JobLifecycleRequest.Action action) {
        Job job = lockCompanyJob(recruiterId, companyId, jobId);
        Instant now = Instant.now();
        JobStatus current = job.getStatus().effectiveAt(job.getDeadline(), now);
        JobStatus next = switch (action) {
            case SUBMIT -> transition(current, JobStatus.PENDING_APPROVAL, JobStatus.DRAFT, JobStatus.REJECTED);
            case PAUSE -> transition(current, JobStatus.PAUSED, JobStatus.PUBLISHED);
            case RESUME -> transition(current, JobStatus.PUBLISHED, JobStatus.PAUSED);
            case CLOSE -> job.getPublishedAt() != null ? JobStatus.CLOSED
                    : transition(current, JobStatus.CLOSED, JobStatus.PUBLISHED, JobStatus.PAUSED, JobStatus.EXPIRED);
        };
        if (current != next) {
            if (action == JobLifecycleRequest.Action.SUBMIT) {
                requireFutureDeadline(job.getDeadline(), now);
                job.setSubmittedAt(now);
                job.setReviewedAt(null);
                job.setReviewedBy(null);
                job.setReviewNote(null);
            }
            job.setStatus(next);
        }
        return flushResponse(job, now);
    }

    @Transactional
    public JobManagementResponse extend(UUID recruiterId, UUID companyId, UUID jobId, Instant deadline) {
        Job job = lockCompanyJob(recruiterId, companyId, jobId);
        Instant now = Instant.now();
        JobStatus status = job.getStatus();
        if (job.getPublishedAt() == null || (status != JobStatus.PUBLISHED
                && status != JobStatus.PAUSED && status != JobStatus.EXPIRED)) {
            throw conflict("Chỉ gia hạn được tin đã duyệt đang tuyển, tạm dừng hoặc hết hạn");
        }
        requireFutureDeadline(deadline, now);
        if (deadline.isBefore(job.getDeadline())) {
            throw conflict("Hạn mới phải sau hạn ứng tuyển hiện tại");
        }
        job.setDeadline(deadline);
        if (status == JobStatus.EXPIRED) {
            job.setStatus(JobStatus.PUBLISHED);
        }
        return flushResponse(job, now);
    }

    @Transactional(readOnly = true)
    public JobStatisticsResponse statistics(UUID recruiterId, UUID companyId, UUID jobId) {
        requirePostingRights(recruiterId, companyId);
        findCompanyJob(companyId, jobId);
        return new JobStatisticsResponse(jobId, jobs.viewCount(jobId), applications.countByJob_Id(jobId));
    }

    @Transactional(readOnly = true)
    public PageResponse<JobManagementResponse> reviewQueue(JobStatus status, int page, int size) {
        Instant now = Instant.now();
        return list(JobSpecification.managementStatus(status, now), now, page, size);
    }

    @Transactional(readOnly = true)
    public JobManagementResponse reviewDetail(UUID jobId) {
        return toResponse(jobs.findById(jobId).orElseThrow(this::jobNotFound), Instant.now());
    }

    @Transactional
    public JobManagementResponse decide(UUID adminId, UUID jobId, AdminJobDecisionRequest decision) {
        Job job = jobs.findForReviewById(jobId).orElseThrow(this::jobNotFound);
        if (job.getStatus() != JobStatus.PENDING_APPROVAL) {
            throw conflict("Tin không ở trạng thái chờ duyệt");
        }
        if (!Objects.equals(job.getVersion(), decision.version())) {
            throw conflict("Nội dung tin đã thay đổi. Vui lòng tải lại trước khi duyệt");
        }
        Instant now = Instant.now();
        if (decision.approved()) {
            if (!Boolean.TRUE.equals(job.getCompany().getVerified())) {
                throw conflict("Doanh nghiệp chưa được xác minh");
            }
            requireFutureDeadline(job.getDeadline(), now);
            job.setPublishedAt(now);
        }
        job.setStatus(decision.approved() ? JobStatus.PUBLISHED : JobStatus.REJECTED);
        job.setReviewedBy(adminId);
        job.setReviewedAt(now);
        job.setReviewNote(decision.reviewNote());
        return flushResponse(job, now);
    }

    private void applyContent(Job job, RecruiterJobCreateRequest request) {
        Industry industry = industries.findById(request.industryId())
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy ngành nghề", HttpStatus.NOT_FOUND));
        requireFutureDeadline(request.deadline(), Instant.now());
        job.setIndustry(industry);
        job.setTitle(request.title().strip());
        job.setDescription(request.description().strip());
        job.setRequirements(request.requirements());
        job.setBenefits(request.benefits());
        job.setProvinceCode(request.provinceCode());
        job.setAddress(request.address());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setSalaryNegotiable(Boolean.TRUE.equals(request.salaryNegotiable()));
        job.setRequiredExperienceYears(request.requiredExperienceYears() == null ? BigDecimal.ZERO : request.requiredExperienceYears());
        job.setEmploymentType(request.employmentType());
        job.setWorkMode(request.workMode());
        job.setJobLevel(request.jobLevel());
        job.setQuantity(request.quantity() == null ? 1 : request.quantity());
        job.setDeadline(request.deadline());
        job.setApplicationEmail(request.applicationEmail());
        job.setApplicationInstructions(request.applicationInstructions());
    }

    private JobStatus transition(JobStatus current, JobStatus next, JobStatus... allowedSources) {
        if (current == next || List.of(allowedSources).contains(current)) {
            return next;
        }
        throw conflict("Không thể chuyển tin từ " + current + " sang " + next);
    }

    private Company lockPostingRights(UUID recruiterId, UUID companyId) {
        Company company = companies.findForPostingByIdAndVerifiedTrue(companyId)
                .orElseThrow(this::postingForbidden);
        memberships.findForPostingByCompanyIdAndRecruiterId(companyId, recruiterId)
                .filter(CompanyRecruiter::isCanPublishJobs)
                .orElseThrow(this::postingForbidden);
        return company;
    }

    private void requirePostingRights(UUID recruiterId, UUID companyId) {
        companies.findByIdAndVerifiedTrue(companyId).orElseThrow(this::postingForbidden);
        memberships.findByCompanyIdAndRecruiterId(companyId, recruiterId)
                .filter(CompanyRecruiter::isCanPublishJobs)
                .orElseThrow(this::postingForbidden);
    }

    private Job findCompanyJob(UUID companyId, UUID jobId) {
        return jobs.findByIdAndCompany_Id(jobId, companyId).orElseThrow(this::jobNotFound);
    }

    private Job lockCompanyJob(UUID recruiterId, UUID companyId, UUID jobId) {
        lockPostingRights(recruiterId, companyId);
        return jobs.findForUpdateByIdAndCompany_Id(jobId, companyId).orElseThrow(this::jobNotFound);
    }

    private void requireFutureDeadline(Instant deadline, Instant now) {
        if (!deadline.isAfter(now)) {
            throw conflict("Hạn ứng tuyển phải ở tương lai");
        }
    }

    private PageResponse<JobManagementResponse> list(Specification<Job> filter, Instant now, int page, int size) {
        PageRequest paging = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50),
                Sort.by(Sort.Direction.DESC, "updatedAt", "id"));
        return PageResponse.from(jobs.findAll(filter, paging).map(job -> toResponse(job, now)));
    }

    private JobManagementResponse flushResponse(Job job, Instant now) {
        jobs.flush();
        return toResponse(job, now);
    }

    private JobManagementResponse toResponse(Job job, Instant now) {
        JobManagementResponse response = jobMapper.toManagementResponse(job);
        response.setSaved(false);
        response.setStatus(job.getStatus().effectiveAt(job.getDeadline(), now));
        return response;
    }

    private DuplicateResourceException jobNotFound() {
        return new DuplicateResourceException("Không tìm thấy tin tuyển dụng", HttpStatus.NOT_FOUND);
    }

    private DuplicateResourceException conflict(String message) {
        return new DuplicateResourceException(message, HttpStatus.CONFLICT);
    }

    private DuplicateResourceException postingForbidden() {
        return new DuplicateResourceException("Bạn chưa có quyền đăng tin cho doanh nghiệp này", HttpStatus.FORBIDDEN);
    }
}
