package com.jubhub.service;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.AdminJobDecisionRequest;
import com.jubhub.model.dto.request.JobLifecycleRequest.Action;
import com.jubhub.model.dto.request.RecruiterJobCreateRequest;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.Industry;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.JobStatus;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.model.enums.WorkMode;
import com.jubhub.respository.CompanyRecruiterRepository;
import com.jubhub.service.implement.RecruiterJobPublishingService;
import com.jubhub.service.interfaces.IJobService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@SpringBootTest
@Transactional
class JobLifecycleTest {
    @Autowired private RecruiterJobPublishingService service;
    @Autowired private IJobService publicJobs;
    @Autowired private CompanyRecruiterRepository memberships;
    @Autowired private EntityManager entityManager;

    @Test
    void recruiterEditsRequireFreshApprovalAndAnAlreadyPublishedJobCanCloseWhilePendingReview() {
        User recruiter = user();
        User admin = user();
        Company company = Company.builder().name("Lifecycle test company").verified(true).build();
        Industry industry = Industry.builder().name("Lifecycle test industry").build();
        entityManager.persist(company);
        entityManager.persist(industry);
        entityManager.flush();
        memberships.setMembership(UUID.randomUUID(), company.getId(), recruiter.getId(), true, false);

        UUID companyId = company.getId();
        UUID recruiterId = recruiter.getId();
        var draft = service.createDraft(recruiterId, companyId, createRequest(industry.getId(), "Initial title"));
        UUID jobId = draft.getId();
        var firstSubmission = service.lifecycle(recruiterId, companyId, jobId, Action.SUBMIT);
        assertThat(firstSubmission.getStatus()).isEqualTo(JobStatus.PENDING_APPROVAL);

        service.update(recruiterId, companyId, jobId, createRequest(industry.getId(), "Edited title"));
        var resubmitted = service.lifecycle(recruiterId, companyId, jobId, Action.SUBMIT);
        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> service.decide(admin.getId(), jobId,
                        new AdminJobDecisionRequest(firstSubmission.getVersion(), true, null)))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT));

        var approved = service.decide(admin.getId(), jobId,
                new AdminJobDecisionRequest(resubmitted.getVersion(), true, null));
        assertThat(approved.getStatus()).isEqualTo(JobStatus.PUBLISHED);
        assertThat(publicJobs.getJobDetail(null, jobId).job().getTitle()).isEqualTo("Edited title");
        assertThat(publicJobs.getJobDetail(null, jobId).job().getId()).isEqualTo(jobId);
        assertThat(service.statistics(recruiterId, companyId, jobId).viewCount()).isEqualTo(2);
        assertThat(service.companyJob(recruiterId, companyId, jobId).getVersion()).isEqualTo(approved.getVersion());

        service.update(recruiterId, companyId, jobId, createRequest(industry.getId(), "Revision before closure"));
        var pending = service.lifecycle(recruiterId, companyId, jobId, Action.SUBMIT);
        assertThat(service.lifecycle(recruiterId, companyId, jobId, Action.CLOSE).getStatus()).isEqualTo(JobStatus.CLOSED);
        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> service.decide(admin.getId(), jobId,
                        new AdminJobDecisionRequest(pending.getVersion(), true, null)))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    private RecruiterJobCreateRequest createRequest(UUID industryId, String title) {
        return new RecruiterJobCreateRequest(industryId, title, "Java development", "Java", null, null, null,
                null, null, false, null, EmploymentType.FULL_TIME, WorkMode.HYBRID, JobLevel.JUNIOR,
                1, Instant.now().plus(7, ChronoUnit.DAYS), null, "Gửi hồ sơ qua JobHub");
    }

    private User user() {
        User user = User.builder().email(UUID.randomUUID() + "@example.test")
                .fullName("Job lifecycle test").passwordHash("unused-in-test").status(UserStatus.ACTIVE).build();
        entityManager.persist(user);
        return user;
    }
}
