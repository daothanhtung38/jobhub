package com.jubhub.service;

import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.Industry;
import com.jubhub.model.entity.Job;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.model.enums.WorkMode;
import com.jubhub.respository.SavedJobRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class SavedJobRepositoryTest {
    @Autowired
    private EntityManager entityManager;

    @Autowired
    private SavedJobRepository savedJobRepository;

    @Test
    void savingIsIdempotentAndDeletingOnlyRemovesTheOwnersBookmark() {
        User owner = persistUser();
        User otherUser = persistUser();
        Job job = persistJob();
        UUID jobId = job.getId();

        assertThat(savedJobRepository.insertIfAbsent(UUID.randomUUID(), owner.getId(), jobId)).isEqualTo(1);
        assertThat(savedJobRepository.insertIfAbsent(UUID.randomUUID(), owner.getId(), jobId)).isZero();
        assertThat(savedJobRepository.insertIfAbsent(UUID.randomUUID(), otherUser.getId(), jobId)).isEqualTo(1);
        assertThat(savedJobRepository.findSavedJobIds(owner.getId(), List.of(jobId))).containsExactly(jobId);
        assertThat(savedJobRepository.findSavedJobIds(owner.getId(), List.of(UUID.randomUUID()))).isEmpty();

        assertThat(savedJobRepository.deleteSavedJob(owner.getId(), jobId)).isEqualTo(1);
        assertThat(savedJobRepository.deleteSavedJob(owner.getId(), jobId)).isZero();
        assertThat(savedJobRepository.existsByUser_IdAndJob_Id(owner.getId(), jobId)).isFalse();
        assertThat(savedJobRepository.existsByUser_IdAndJob_Id(otherUser.getId(), jobId)).isTrue();
    }

    private User persistUser() {
        User user = User.builder()
                .email(UUID.randomUUID() + "@example.test")
                .fullName("Saved job test")
                .passwordHash("unused-in-test")
                .status(UserStatus.ACTIVE)
                .build();
        entityManager.persist(user);
        return user;
    }

    private Job persistJob() {
        Company company = Company.builder().name("Saved job test company").build();
        Industry industry = Industry.builder().name("Saved job test industry").build();
        entityManager.persist(company);
        entityManager.persist(industry);

        Job job = Job.builder()
                .company(company)
                .industry(industry)
                .title("Backend Developer")
                .description("Saved job repository test")
                .employmentType(EmploymentType.FULL_TIME)
                .workMode(WorkMode.REMOTE)
                .jobLevel(JobLevel.JUNIOR)
                .deadline(Instant.now().plus(1, ChronoUnit.DAYS))
                .build();
        entityManager.persist(job);
        entityManager.flush();
        return job;
    }
}
