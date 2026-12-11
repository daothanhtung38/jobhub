package com.jubhub.service;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.JobApplicationCreateRequest;
import com.jubhub.model.dto.response.JobApplicationDetailResponse;
import com.jubhub.model.entity.CandidateCv;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.Industry;
import com.jubhub.model.entity.Job;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CvType;
import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobApplicationStatus;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.JobStatus;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.model.enums.WorkMode;
import com.jubhub.respository.CompanyRecruiterRepository;
import com.jubhub.service.implement.JobApplicationService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@SpringBootTest
@Transactional
class JobApplicationServiceTest {
    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JobApplicationService service;

    @Autowired
    private CompanyRecruiterRepository recruiterRepository;

    @Test
    void submittedCvRemainsAvailableAfterEditingAndDeletingTheSourceCv() {
        User applicant = persistUser();
        CandidateCv source = persistOnlineCv(applicant);
        Job job = persistPublishedJob();
        entityManager.flush();

        UUID sourceId = source.getId();
        UUID applicantId = applicant.getId();
        UUID applicationId = service.apply(applicantId, new JobApplicationCreateRequest(
                job.getId(), sourceId, "My cover letter")).id();

        source.setTitle("Edited CV");
        source.setContentJson("{\"skills\":[]}");
        entityManager.flush();
        entityManager.remove(source);
        entityManager.flush();
        entityManager.clear();

        var detail = service.applicantDetail(applicantId, applicationId);
        assertThat(detail.application().sourceCvId()).isEqualTo(sourceId);
        assertThat(detail.application().cvTitle()).isEqualTo("Original CV");
        assertThat(detail.cvContent().path("skills").path(0).path("name").asString()).isEqualTo("Java");
        assertThat(detail.coverLetter()).isEqualTo("My cover letter");
        assertThat(detail.history()).singleElement()
                .satisfies(event -> assertThat(event.status()).isEqualTo(JobApplicationStatus.APPLIED));
    }

    @Test
    void recruiterRecordsEveryStageAndRepeatedUpdatesDoNotCreateExtraEvents() {
        User applicant = persistUser();
        CandidateCv source = persistOnlineCv(applicant);
        Job job = persistPublishedJob();
        UUID recruiterId = assignRecruiter(job);
        UUID applicationId = service.apply(applicant.getId(), new JobApplicationCreateRequest(
                job.getId(), source.getId(), null)).id();
        List<JobApplicationStatus> stages = List.of(
                JobApplicationStatus.REVIEWING, JobApplicationStatus.SHORTLISTED, JobApplicationStatus.INTERVIEW,
                JobApplicationStatus.OFFERED, JobApplicationStatus.HIRED);

        for (JobApplicationStatus stage : stages) {
            assertThat(service.updateStatus(recruiterId, applicationId, stage).status()).isEqualTo(stage);
        }
        service.updateStatus(recruiterId, applicationId, JobApplicationStatus.HIRED);
        var detail = service.applicantDetail(applicant.getId(), applicationId);
        assertThat(detail.history()).extracting(JobApplicationDetailResponse.StatusEvent::status)
                .containsExactly(JobApplicationStatus.APPLIED, JobApplicationStatus.REVIEWING,
                        JobApplicationStatus.SHORTLISTED, JobApplicationStatus.INTERVIEW,
                        JobApplicationStatus.OFFERED, JobApplicationStatus.HIRED);
        assertThat(service.notifications(applicant.getId(), 0, 10).getTotalElements()).isEqualTo(6);
        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> service.withdraw(applicant.getId(), applicationId))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void onlyApplicantCanWithdrawAndRecruiterCannotReopenWithdrawnApplication() {
        User applicant = persistUser();
        User anotherApplicant = persistUser();
        CandidateCv source = persistOnlineCv(applicant);
        Job job = persistPublishedJob();
        UUID recruiterId = assignRecruiter(job);
        UUID applicationId = service.apply(applicant.getId(), new JobApplicationCreateRequest(
                job.getId(), source.getId(), null)).id();

        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> service.withdraw(anotherApplicant.getId(), applicationId))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> service.updateStatus(recruiterId, applicationId, JobApplicationStatus.WITHDRAWN))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        assertThat(service.withdraw(applicant.getId(), applicationId).status())
                .isEqualTo(JobApplicationStatus.WITHDRAWN);
        service.withdraw(applicant.getId(), applicationId);
        assertThat(service.recruiterDetail(recruiterId, applicationId).history())
                .extracting(JobApplicationDetailResponse.StatusEvent::status)
                .containsExactly(JobApplicationStatus.APPLIED, JobApplicationStatus.WITHDRAWN);
        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> service.updateStatus(recruiterId, applicationId, JobApplicationStatus.REVIEWING))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    private User persistUser() {
        User user = User.builder()
                .email(UUID.randomUUID() + "@example.test")
                .fullName("Application service test")
                .passwordHash("unused-in-test")
                .status(UserStatus.ACTIVE)
                .build();
        entityManager.persist(user);
        return user;
    }

    private CandidateCv persistOnlineCv(User applicant) {
        CandidateProfile profile = CandidateProfile.builder().user(applicant).build();
        entityManager.persist(profile);
        CandidateCv cv = CandidateCv.builder()
                .candidate(profile)
                .title("Original CV")
                .cvType(CvType.ONLINE)
                .contentJson("{\"skills\":[{\"name\":\"Java\"}]}")
                .build();
        entityManager.persist(cv);
        return cv;
    }

    private UUID assignRecruiter(Job job) {
        User recruiter = persistUser();
        entityManager.flush();
        recruiterRepository.assign(UUID.randomUUID(), job.getCompany().getId(), recruiter.getId());
        return recruiter.getId();
    }

    private Job persistPublishedJob() {
        Company company = Company.builder().name("Snapshot test company").verified(true).build();
        Industry industry = Industry.builder().name("Snapshot test industry").build();
        entityManager.persist(company);
        entityManager.persist(industry);
        Instant now = Instant.now();
        Job job = Job.builder()
                .company(company)
                .industry(industry)
                .title("Backend Developer")
                .description("Snapshot test opening")
                .employmentType(EmploymentType.FULL_TIME)
                .workMode(WorkMode.REMOTE)
                .jobLevel(JobLevel.JUNIOR)
                .status(JobStatus.PUBLISHED)
                .publishedAt(now.minus(1, ChronoUnit.DAYS))
                .deadline(now.plus(1, ChronoUnit.DAYS))
                .build();
        entityManager.persist(job);
        return job;
    }
}
