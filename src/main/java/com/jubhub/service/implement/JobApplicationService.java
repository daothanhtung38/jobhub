package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.JobApplicationCreateRequest;
import com.jubhub.model.dto.response.CandidateCvDownload;
import com.jubhub.model.dto.response.JobApplicationDetailResponse;
import com.jubhub.model.dto.response.JobApplicationNotificationResponse;
import com.jubhub.model.dto.response.JobApplicationSummaryResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.entity.CandidateCv;
import com.jubhub.model.entity.Job;
import com.jubhub.model.entity.JobApplication;
import com.jubhub.model.entity.JobApplicationCvSnapshot;
import com.jubhub.model.entity.JobApplicationEvent;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CvType;
import com.jubhub.model.enums.JobApplicationStatus;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.respository.CandidateCvRepository;
import com.jubhub.respository.JobApplicationCvSnapshotRepository;
import com.jubhub.respository.JobApplicationEventRepository;
import com.jubhub.respository.JobApplicationRepository;
import com.jubhub.respository.JobRepository;
import com.jubhub.respository.UserRepository;
import com.jubhub.specification.JobSpecification;
import com.jubhub.storage.CandidateCvFileStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.NoSuchFileException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobApplicationService {
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final CandidateCvRepository cvRepository;
    private final JobApplicationRepository applicationRepository;
    private final JobApplicationCvSnapshotRepository snapshotRepository;
    private final JobApplicationEventRepository eventRepository;
    private final CandidateCvFileStorage fileStorage;
    private final JsonMapper jsonMapper;

    @Transactional
    public JobApplicationSummaryResponse apply(UUID applicantId, JobApplicationCreateRequest request) {
        // Tuần tự hóa các lần gửi đồng thời của cùng một ứng viên.
        User applicant = userRepository.findForUpdateById(applicantId)
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> failure("Tài khoản ứng viên không hoạt động", HttpStatus.FORBIDDEN));

        if (applicationRepository.existsByApplicant_IdAndJob_Id(applicantId, request.jobId())) {
            throw failure("Bạn đã ứng tuyển vào công việc này", HttpStatus.CONFLICT);
        }

        Job job = jobRepository.findForApplication(request.jobId())
                .filter(item -> Boolean.TRUE.equals(item.getCompany().getVerified()))
                .orElseThrow(() -> failure("Không tìm thấy tin tuyển dụng", HttpStatus.NOT_FOUND));
        boolean open = jobRepository.exists(JobSpecification.publicJobs(Instant.now())
                .and((root, query, cb) -> cb.equal(root.get("id"), request.jobId())));
        if (!open) {
            throw closedJob();
        }

        CandidateCv cv = cvRepository.findForUpdateByIdAndCandidate_User_Id(request.cvId(), applicantId)
                .orElseThrow(() -> failure("Không tìm thấy CV của bạn", HttpStatus.NOT_FOUND));
        boolean online = cv.getCvType() == CvType.ONLINE;
        String cvContent = online ? cv.getContentJson() : null;
        if (online && cvContent == null) {
            cvContent = "{}";
        }
        byte[] pdf = online ? null : readSourcePdf(cv);

        if (!job.getDeadline().isAfter(Instant.now())) {
            throw closedJob();
        }

        JobApplication application = applicationRepository.saveAndFlush(JobApplication.builder()
                .applicant(applicant)
                .applicantName(applicant.getFullName())
                .job(job)
                .jobTitle(job.getTitle())
                .company(job.getCompany())
                .companyName(job.getCompany().getName())
                .coverLetter(request.coverLetter())
                .sourceCvId(cv.getId())
                .cvType(cv.getCvType())
                .cvTitle(cv.getTitle())
                .cvTargetPosition(cv.getTargetPosition())
                .cvTemplateId(cv.getTemplateId())
                .cvFileName(cv.getOriginalFileName())
                .build());
        snapshotRepository.save(new JobApplicationCvSnapshot(application.getId(), cvContent, pdf));
        addStatusEvent(application);
        return toSummary(application);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobApplicationSummaryResponse> applicantHistory(UUID applicantId, int page, int size) {
        return PageResponse.from(applicationRepository.findByApplicant_Id(applicantId, paging(page, size))
                .map(this::toSummary));
    }

    @Transactional(readOnly = true)
    public PageResponse<JobApplicationSummaryResponse> recruiterInbox(UUID recruiterId, int page, int size) {
        return PageResponse.from(applicationRepository.findForRecruiter(recruiterId, paging(page, size))
                .map(this::toSummary));
    }

    @Transactional(readOnly = true)
    public JobApplicationDetailResponse applicantDetail(UUID applicantId, UUID applicationId) {
        return toDetail(findForApplicant(applicantId, applicationId));
    }

    @Transactional(readOnly = true)
    public JobApplicationDetailResponse recruiterDetail(UUID recruiterId, UUID applicationId) {
        return toDetail(findForRecruiter(recruiterId, applicationId));
    }

    @Transactional(readOnly = true)
    public CandidateCvDownload applicantPdf(UUID applicantId, UUID applicationId) {
        return toPdfDownload(findForApplicant(applicantId, applicationId));
    }

    @Transactional(readOnly = true)
    public CandidateCvDownload recruiterPdf(UUID recruiterId, UUID applicationId) {
        return toPdfDownload(findForRecruiter(recruiterId, applicationId));
    }

    @Transactional
    public JobApplicationSummaryResponse updateStatus(UUID recruiterId, UUID applicationId,
                                                     JobApplicationStatus next) {
        JobApplication application = applicationRepository.findForRecruiterUpdate(applicationId, recruiterId)
                .orElseThrow(this::applicationNotFound);
        JobApplicationStatus current = application.getStatus();
        if (!current.canBeUpdatedByRecruiter(next)) {
            throw failure("Không thể chuyển hồ sơ từ " + current + " sang " + next, HttpStatus.CONFLICT);
        }
        return changeStatus(application, next);
    }

    @Transactional
    public JobApplicationSummaryResponse withdraw(UUID applicantId, UUID applicationId) {
        JobApplication application = applicationRepository.findForUpdateByIdAndApplicant_Id(applicationId, applicantId)
                .orElseThrow(this::applicationNotFound);
        if (!application.getStatus().canBeWithdrawnByApplicant()) {
            throw failure("Không thể rút hồ sơ ở trạng thái " + application.getStatus(), HttpStatus.CONFLICT);
        }
        return changeStatus(application, JobApplicationStatus.WITHDRAWN);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobApplicationNotificationResponse> notifications(UUID applicantId, int page, int size) {
        return PageResponse.from(eventRepository.findByApplication_Applicant_Id(applicantId, paging(page, size))
                .map(event -> new JobApplicationNotificationResponse(
                        event.getId(), event.getApplication().getId(), event.getStatus(),
                        event.getStatus().notificationMessage(event.getApplication().getJobTitle()),
                        event.getCreatedAt(), event.getReadAt())));
    }

    @Transactional
    public void markNotificationRead(UUID applicantId, UUID notificationId) {
        JobApplicationEvent event = eventRepository.findForUpdateByIdAndApplication_Applicant_Id(
                        notificationId, applicantId)
                .orElseThrow(() -> failure("Không tìm thấy thông báo", HttpStatus.NOT_FOUND));
        if (event.getReadAt() == null) {
            event.setReadAt(Instant.now());
        }
    }

    private JobApplication findForApplicant(UUID applicantId, UUID applicationId) {
        return applicationRepository.findByIdAndApplicant_Id(applicationId, applicantId)
                .orElseThrow(this::applicationNotFound);
    }

    private JobApplication findForRecruiter(UUID recruiterId, UUID applicationId) {
        return applicationRepository.findOneForRecruiter(applicationId, recruiterId)
                .orElseThrow(this::applicationNotFound);
    }

    private JobApplicationSummaryResponse toSummary(JobApplication application) {
        return new JobApplicationSummaryResponse(
                application.getId(), application.getJob().getId(), application.getJobTitle(),
                application.getCompany().getId(), application.getCompanyName(), application.getApplicantName(),
                application.getSourceCvId(), application.getCvTitle(), application.getCvType(), application.getStatus(),
                application.getCreatedAt(), application.getUpdatedAt());
    }

    private JobApplicationDetailResponse toDetail(JobApplication application) {
        JsonNode cvContent = application.getCvType() == CvType.ONLINE
                ? jsonMapper.readTree(getSnapshot(application.getId()).getContentJson()) : null;
        List<JobApplicationDetailResponse.StatusEvent> history = eventRepository
                .findByApplication_IdOrderByCreatedAtAscIdAsc(application.getId()).stream()
                .map(event -> new JobApplicationDetailResponse.StatusEvent(event.getStatus(), event.getCreatedAt()))
                .toList();
        return new JobApplicationDetailResponse(toSummary(application), application.getCoverLetter(),
                application.getCvTargetPosition(), application.getCvTemplateId(), application.getCvFileName(),
                cvContent, history);
    }

    private CandidateCvDownload toPdfDownload(JobApplication application) {
        if (application.getCvType() != CvType.UPLOADED) {
            throw failure("Hồ sơ này không có CV PDF", HttpStatus.NOT_FOUND);
        }
        byte[] pdf = getSnapshot(application.getId()).getPdfContent();
        String name = StringUtils.hasText(application.getCvFileName())
                ? application.getCvFileName() : "CV-" + application.getId() + ".pdf";
        return new CandidateCvDownload(name, pdf.length, new ByteArrayResource(pdf));
    }

    private JobApplicationCvSnapshot getSnapshot(UUID applicationId) {
        return snapshotRepository.findById(applicationId)
                .orElseThrow(() -> failure("Không tìm thấy bản CV đã nộp", HttpStatus.NOT_FOUND));
    }

    private byte[] readSourcePdf(CandidateCv cv) {
        try {
            Resource resource = fileStorage.load(cv.getFileKey());
            long size = resource.contentLength();
            if (size < 1 || size >= Integer.MAX_VALUE || (cv.getFileSize() != null && size != cv.getFileSize())) {
                throw failure("Tệp CV PDF không hợp lệ", HttpStatus.CONFLICT);
            }
            try (InputStream input = resource.getInputStream()) {
                byte[] bytes = input.readNBytes((int) size + 1);
                if (bytes.length != size) {
                    throw failure("Tệp CV PDF đã thay đổi trong lúc gửi hồ sơ", HttpStatus.CONFLICT);
                }
                return bytes;
            }
        } catch (NoSuchFileException ex) {
            throw failure("Không tìm thấy tệp CV PDF nguồn", HttpStatus.CONFLICT);
        } catch (IOException ex) {
            log.error("Không thể đọc tệp CV {} khi ứng tuyển", cv.getId(), ex);
            throw failure("Kho lưu trữ CV chưa sẵn sàng", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private void addStatusEvent(JobApplication application) {
        eventRepository.save(JobApplicationEvent.builder()
                .application(application)
                .status(application.getStatus())
                .build());
    }

    private JobApplicationSummaryResponse changeStatus(JobApplication application, JobApplicationStatus next) {
        if (application.getStatus() != next) {
            application.setStatus(next);
            applicationRepository.flush();
            addStatusEvent(application);
        }
        return toSummary(application);
    }

    private PageRequest paging(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    private DuplicateResourceException applicationNotFound() {
        return failure("Không tìm thấy hồ sơ ứng tuyển", HttpStatus.NOT_FOUND);
    }

    private DuplicateResourceException closedJob() {
        return failure("Tin tuyển dụng không còn nhận hồ sơ", HttpStatus.CONFLICT);
    }

    private DuplicateResourceException failure(String message, HttpStatus status) {
        return new DuplicateResourceException(message, status);
    }
}
