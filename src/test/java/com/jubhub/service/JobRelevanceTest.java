package com.jubhub.service;

import com.jubhub.model.dto.request.JobSearchRequest;
import com.jubhub.model.dto.response.JobSummaryResponse;
import com.jubhub.model.entity.CandidateJobPreference;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.Industry;
import com.jubhub.model.entity.Job;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.JobSortType;
import com.jubhub.model.enums.JobStatus;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.model.enums.WorkMode;
import com.jubhub.service.interfaces.IJobService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class JobRelevanceTest {
    @Autowired
    private EntityManager entityManager;

    @Autowired
    private IJobService jobService;

    @Test
    void candidatePreferencesRankAnOlderJobAheadOfANewerJobBeforePaging() {
        String keyword = "job-ranking-" + UUID.randomUUID();
        Instant now = Instant.now();
        Company company = Company.builder().name("Ranking test company").verified(true).build();
        Industry industry = Industry.builder().name("Ranking test industry").build();
        entityManager.persist(company);
        entityManager.persist(industry);

        Job newer = jobForRanking(company, industry, keyword + " general role", "01", now.minus(1, ChronoUnit.HOURS));
        Job preferred = jobForRanking(company, industry, keyword + " Backend Developer", "79", now.minus(2, ChronoUnit.DAYS));
        entityManager.persist(newer);
        entityManager.persist(preferred);

        User candidate = User.builder()
                .email(UUID.randomUUID() + "@example.test")
                .fullName("Job relevance test")
                .passwordHash("unused-in-test")
                .status(UserStatus.ACTIVE)
                .build();
        CandidateProfile profile = CandidateProfile.builder().user(candidate).yearsOfExperience(BigDecimal.ONE).build();
        entityManager.persist(candidate);
        entityManager.persist(profile);
        entityManager.persist(CandidateJobPreference.builder()
                .candidate(profile)
                .preferredJobTitle("Backend Developer")
                .preferredLocations(Set.of("79"))
                .build());
        entityManager.flush();
        entityManager.clear();

        JobSearchRequest request = JobSearchRequest.builder()
                .keyword(keyword)
                .industryId(industry.getId())
                .sortBy(JobSortType.RELEVANCE)
                .page(0)
                .size(1)
                .build();
        assertThat(jobService.searchJobs(null, request).getContent())
                .extracting(JobSummaryResponse::getId)
                .containsExactly(newer.getId());

        var ranked = jobService.searchJobs(candidate, request);
        assertThat(ranked.getTotalElements()).isEqualTo(2);
        assertThat(ranked.getContent()).extracting(JobSummaryResponse::getId).containsExactly(preferred.getId());

        request.setPage(1);
        assertThat(jobService.searchJobs(candidate, request).getContent())
                .extracting(JobSummaryResponse::getId)
                .containsExactly(newer.getId());

        request.setKeyword(null);
        request.setPage(0);
        assertThat(jobService.searchJobs(null, request).getContent())
                .extracting(JobSummaryResponse::getId)
                .containsExactly(newer.getId());
    }

    private Job jobForRanking(Company company, Industry industry, String title, String province, Instant publishedAt) {
        return Job.builder()
                .company(company)
                .industry(industry)
                .title(title)
                .description("Job ranking tests")
                .provinceCode(province)
                .requiredExperienceYears(BigDecimal.ONE)
                .employmentType(EmploymentType.FULL_TIME)
                .workMode(WorkMode.REMOTE)
                .jobLevel(JobLevel.JUNIOR)
                .status(JobStatus.PUBLISHED)
                .publishedAt(publishedAt)
                .deadline(Instant.now().plus(3, ChronoUnit.DAYS))
                .build();
    }
}
