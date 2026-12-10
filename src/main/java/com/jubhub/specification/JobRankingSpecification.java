package com.jubhub.specification;

import com.jubhub.model.entity.CandidateJobPreference;
import com.jubhub.model.entity.Job;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collection;

public final class JobRankingSpecification {
    private static final int KEYWORD_POINTS = 30;
    private static final int PREFERRED_TITLE_POINTS = 25;
    private static final int LOCATION_POINTS = 15;
    private static final int SALARY_POINTS = 15;
    private static final int JOB_LEVEL_POINTS = 10;
    private static final int EMPLOYMENT_TYPE_POINTS = 10;
    private static final int WORK_MODE_POINTS = 10;
    private static final int EXPERIENCE_POINTS = 10;

    private JobRankingSpecification() {
    }

    public static Specification<Job> rank(
            String keyword, CandidateJobPreference preference, BigDecimal experienceYears) {
        return (job, query, cb) -> {
            if (query == null || !Job.class.equals(query.getResultType())) {
                return cb.conjunction();
            }
            if (!StringUtils.hasText(keyword) && preference == null && experienceYears == null) {
                query.orderBy(cb.desc(job.get("publishedAt")), cb.desc(job.get("id")));
                return cb.conjunction();
            }

            Expression<Integer> score = titlePoints(job, cb, keyword, KEYWORD_POINTS);
            if (preference != null) {
                score = cb.sum(score, preferencePoints(job, cb, preference));
            }
            if (experienceYears != null) {
                score = cb.sum(score, points(cb,
                        cb.lessThanOrEqualTo(job.<BigDecimal>get("requiredExperienceYears"), experienceYears),
                        EXPERIENCE_POINTS));
            }

            query.orderBy(cb.desc(score), cb.desc(job.get("publishedAt")), cb.desc(job.get("id")));
            return cb.conjunction();
        };
    }

    private static Expression<Integer> preferencePoints(
            Root<Job> job, CriteriaBuilder cb, CandidateJobPreference preference) {
        Expression<Integer> score = titlePoints(job, cb, preference.getPreferredJobTitle(), PREFERRED_TITLE_POINTS);
        score = cb.sum(score, matchingPoints(cb, job.get("provinceCode"), preference.getPreferredLocations(), LOCATION_POINTS));
        score = cb.sum(score, matchingPoints(cb, job.get("jobLevel"), preference.getJobLevels(), JOB_LEVEL_POINTS));
        score = cb.sum(score, matchingPoints(cb, job.get("employmentType"), preference.getEmploymentTypes(), EMPLOYMENT_TYPE_POINTS));
        score = cb.sum(score, matchingPoints(cb, job.get("workMode"), preference.getWorkModes(), WORK_MODE_POINTS));

        BigDecimal minimum = preference.getExpectedSalaryMin();
        BigDecimal maximum = preference.getExpectedSalaryMax();
        if (!Boolean.TRUE.equals(preference.getSalaryNegotiable())
                && "VND".equalsIgnoreCase(preference.getSalaryCurrency())
                && minimum != null && maximum != null) {
            Predicate salaryMatches = cb.and(
                    cb.isFalse(job.get("salaryNegotiable")),
                    cb.greaterThanOrEqualTo(job.<BigDecimal>get("salaryMax"), minimum),
                    cb.lessThanOrEqualTo(job.<BigDecimal>get("salaryMin"), maximum));
            score = cb.sum(score, points(cb, salaryMatches, SALARY_POINTS));
        }

        return score;
    }

    private static Expression<Integer> titlePoints(Root<Job> job, CriteriaBuilder cb, String text, int weight) {
        if (!StringUtils.hasText(text)) {
            return cb.literal(0);
        }
        Predicate matches = cb.like(cb.lower(job.<String>get("title")), JobSpecification.toLikePattern(text), '\\');
        return points(cb, matches, weight);
    }

    private static Expression<Integer> matchingPoints(
            CriteriaBuilder cb, Path<?> field, Collection<?> preferences, int weight) {
        if (preferences == null || preferences.isEmpty()) {
            return cb.literal(0);
        }
        return points(cb, field.in(preferences), weight);
    }

    private static Expression<Integer> points(CriteriaBuilder cb, Predicate condition, int weight) {
        return cb.<Integer>selectCase().when(condition, weight).otherwise(0);
    }
}
