package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.JobMapper;
import com.jubhub.model.dto.request.JobSearchRequest;
import com.jubhub.model.dto.response.CompanyBranchResponse;
import com.jubhub.model.dto.response.CompanyDetailResponse;
import com.jubhub.model.dto.response.CompanyPageResponse;
import com.jubhub.model.dto.response.JobDetailResponse;
import com.jubhub.model.dto.response.JobSummaryResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.entity.CandidateJobPreference;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.Job;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.JobSortType;
import com.jubhub.model.enums.RoleType;
import com.jubhub.respository.CandidateJobPreferenceRepository;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.respository.CompanyBranchRepository;
import com.jubhub.respository.CompanyRepository;
import com.jubhub.respository.JobApplicationRepository;
import com.jubhub.respository.JobRepository;
import com.jubhub.respository.SavedJobRepository;
import com.jubhub.service.interfaces.IJobService;
import com.jubhub.specification.JobRankingSpecification;
import com.jubhub.specification.JobSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements IJobService {
    private static final Sort NEWEST = Sort.by(Sort.Direction.DESC, "publishedAt", "id");
    private static final Sort OLDEST = Sort.by(Sort.Direction.ASC, "publishedAt", "id");

    private final JobRepository jobRepository;
    private final SavedJobRepository savedJobRepository;
    private final JobApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;
    private final CompanyBranchRepository companyBranches;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateJobPreferenceRepository candidateJobPreferenceRepository;
    private final JobMapper jobMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobSummaryResponse> searchJobs(User currentUser, JobSearchRequest request) {
        return executeSearch(currentUser, request, false);
    }

    @Override
    @Transactional
    public JobDetailResponse getJobDetail(User currentUser, UUID jobId) {
        Job job = findPublicJob(jobId);
        JobSummaryResponse summary = jobMapper.toSummaryResponse(job);
        summary.setSaved(currentUser != null && savedJobRepository.existsByUser_IdAndJob_Id(currentUser.getId(), jobId));
        boolean applied = currentUser != null
                && currentUser.getRoles().stream().anyMatch(role -> role.getName() == RoleType.ROLE_CANDIDATE)
                && applicationRepository.existsByApplicant_IdAndJob_Id(currentUser.getId(), jobId);
        jobRepository.incrementViewCount(jobId);
        return new JobDetailResponse(summary, job.getDescription(), job.getRequirements(), job.getBenefits(),
                job.getAddress(), job.getQuantity(), jobMapper.toCompanyDetailResponse(job.getCompany()), applied,
                job.getApplicationEmail(), job.getApplicationInstructions());
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyDetailResponse getCompanyDetail(UUID companyId) {
        return companyRepository.findByIdAndVerifiedTrue(companyId)
                .map(jobMapper::toCompanyDetailResponse)
                .orElseThrow(() -> new DuplicateResourceException("Doanh nghiệp không tồn tại", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyPageResponse getCompanyPage(UUID companyId, User candidate, int page, int size) {
        CompanyDetailResponse company = getCompanyDetail(companyId);
        List<CompanyBranchResponse> branches = companyBranches.findByCompany_IdOrderByNameAscIdAsc(companyId)
                .stream().map(CompanyBranchResponse::from).toList();
        Specification<Job> filters = JobSpecification.publicJobs(Instant.now())
                .and(JobSpecification.forCompany(companyId));
        Page<Job> jobs = jobRepository.findAll(filters, PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50), NEWEST));
        return new CompanyPageResponse(company, branches, toSummaryPage(jobs, candidate, false));
    }

    @Override
    @Transactional
    public void saveJob(User currentUser, UUID jobId) {
        Job job = findPublicJob(jobId);
        savedJobRepository.insertIfAbsent(UUID.randomUUID(), currentUser.getId(), job.getId());
    }

    @Override
    @Transactional
    public void unsaveJob(User currentUser, UUID jobId) {
        savedJobRepository.deleteSavedJob(currentUser.getId(), jobId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobSummaryResponse> getSavedJobs(User currentUser, JobSearchRequest request) {
        return executeSearch(currentUser, request, true);
    }

    private PageResponse<JobSummaryResponse> executeSearch(User currentUser, JobSearchRequest request, boolean savedOnly) {
        Specification<Job> filters = JobSpecification.publicJobs(Instant.now()).and(JobSpecification.search(request));
        if (savedOnly) {
            filters = filters.and(JobSpecification.savedBy(currentUser.getId()));
        }

        int page = request.getPage() == null ? 0 : request.getPage();
        int size = request.getSize() == null ? 10 : request.getSize();
        PageRequest paging = PageRequest.of(page, size);

        JobSortType sortBy = request.getSortBy() == null ? JobSortType.NEWEST : request.getSortBy();
        Page<Job> jobs = switch (sortBy) {
            case NEWEST -> jobRepository.findAll(filters, paging.withSort(NEWEST));
            case OLDEST -> jobRepository.findAll(filters, paging.withSort(OLDEST));
            case SALARY_HIGH_TO_LOW -> jobRepository.findAll(
                    filters.and(JobSpecification.orderBySalary()), filters, paging);
            case RELEVANCE -> jobRepository.findAll(
                    filters.and(relevanceRanking(currentUser, request.getKeyword())), filters, paging);
        };

        return toSummaryPage(jobs, currentUser, savedOnly);
    }

    private PageResponse<JobSummaryResponse> toSummaryPage(Page<Job> jobs, User currentUser, boolean savedOnly) {
        Set<UUID> savedIds = savedOnly ? Set.of() : findSavedIds(currentUser, jobs);
        return PageResponse.from(jobs.map(job -> {
            JobSummaryResponse response = jobMapper.toSummaryResponse(job);
            response.setSaved(savedOnly || savedIds.contains(job.getId()));
            return response;
        }));
    }

    private Specification<Job> relevanceRanking(User currentUser, String keyword) {
        CandidateProfile profile = currentUser == null ? null
                : candidateProfileRepository.findByUserId(currentUser.getId()).orElse(null);
        CandidateJobPreference preference = profile == null ? null
                : candidateJobPreferenceRepository.findByCandidate_Id(profile.getId()).orElse(null);
        return JobRankingSpecification.rank(keyword, preference, profile == null ? null : profile.getYearsOfExperience());
    }

    private Job findPublicJob(UUID jobId) {
        Specification<Job> filters = JobSpecification.publicJobs(Instant.now())
                .and((job, query, cb) -> cb.equal(job.get("id"), jobId));
        return jobRepository.findOne(filters)
                .orElseThrow(() -> new DuplicateResourceException(
                        "Tin tuyển dụng không tồn tại hoặc không còn hoạt động", HttpStatus.NOT_FOUND));
    }

    private Set<UUID> findSavedIds(User currentUser, Page<Job> jobs) {
        if (currentUser == null || jobs.isEmpty()) {
            return Set.of();
        }
        List<UUID> jobIds = jobs.getContent().stream().map(Job::getId).toList();
        return Set.copyOf(savedJobRepository.findSavedJobIds(currentUser.getId(), jobIds));
    }
}
