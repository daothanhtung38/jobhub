package com.jubhub.specification;

import com.jubhub.model.entity.Job;
import com.jubhub.model.entity.SavedJob;
import com.jubhub.model.enums.JobStatus;
import com.jubhub.model.dto.request.JobSearchRequest;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class JobSpecification {

    private JobSpecification() {
    }

    public static Specification<Job> forCompany(UUID companyId) {
        return (job, query, cb) -> cb.equal(job.get("company").get("id"), companyId);
    }

    public static Specification<Job> managementStatus(JobStatus status, Instant now) {
        return (job, query, cb) -> {
            if (status == null) {
                return cb.conjunction();
            }
            Predicate storedStatus = cb.equal(job.get("status"), status);
            if (status == JobStatus.PUBLISHED || status == JobStatus.PAUSED) {
                return cb.and(storedStatus, cb.greaterThan(job.<Instant>get("deadline"), now));
            }
            if (status == JobStatus.EXPIRED) {
                return cb.or(storedStatus, cb.and(job.get("status").in(JobStatus.PUBLISHED, JobStatus.PAUSED),
                        cb.lessThanOrEqualTo(job.<Instant>get("deadline"), now)));
            }
            return storedStatus;
        };
    }

    public static Specification<Job> publicJobs(Instant now) {

        return (root, query, cb) -> cb.and(

                cb.equal(
                        root.get("status"),
                        JobStatus.PUBLISHED
                ),

                cb.greaterThan(
                        root.<Instant>get("deadline"),
                        now
                ),

                cb.lessThanOrEqualTo(
                        root.<Instant>get("publishedAt"),
                        now
                ),

                cb.isTrue(
                        root.get("company").get("verified")
                )
        );
    }

    public static Specification<Job> search(JobSearchRequest request) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // 1. Tìm kiếm theo từ khóa
            if (request.getKeyword() != null
                    && !request.getKeyword().isBlank()) {

                String keyword = toLikePattern(
                        request.getKeyword()
                );

                Predicate title = cb.like(
                        cb.lower(root.get("title")),
                        keyword,
                        '\\'
                );

                Predicate description = cb.like(
                        cb.lower(root.get("description")),
                        keyword,
                        '\\'
                );

                Predicate company = cb.like(
                        cb.lower(
                                root.get("company").get("name")
                        ),
                        keyword,
                        '\\'
                );

                predicates.add(
                        cb.or(title, description, company)
                );

            }

            // 2. Lọc địa điểm
            if (request.getProvinceCode() != null
                    && !request.getProvinceCode().isBlank()) {

                predicates.add(
                        cb.equal(
                                root.get("provinceCode"),
                                request.getProvinceCode().trim()
                        )
                );
            }

            // 3. Lọc ngành nghề
            if (request.getIndustryId() != null) {

                predicates.add(
                        cb.equal(
                                root.get("industry").get("id"),
                                request.getIndustryId()
                        )
                );
            }

            // 4. Lọc mức lương
            if (request.getSalaryMin() != null) {

                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("salaryMax"),
                                request.getSalaryMin()
                        )
                );
            }

            if (request.getSalaryMax() != null) {

                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("salaryMin"),
                                request.getSalaryMax()
                        )
                );
            }

            // Không đưa lương thỏa thuận vào bộ lọc số
            if (request.getSalaryMin() != null
                    || request.getSalaryMax() != null) {

                predicates.add(
                        cb.isFalse(root.get("salaryNegotiable"))
                );
            }

            // 5. Lọc kinh nghiệm
            if (request.getExperienceYears() != null) {

                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("requiredExperienceYears"),
                                request.getExperienceYears()
                        )
                );
            }

            // 6. Lọc loại hình công việc
            if (request.getEmploymentType() != null) {

                predicates.add(
                        cb.equal(
                                root.get("employmentType"),
                                request.getEmploymentType()
                        )
                );
            }

            // 7. Lọc mô hình làm việc
            if (request.getWorkMode() != null) {

                predicates.add(
                        cb.equal(
                                root.get("workMode"),
                                request.getWorkMode()
                        )
                );
            }

            // 8. Lọc cấp bậc
            if (request.getJobLevel() != null) {

                predicates.add(
                        cb.equal(
                                root.get("jobLevel"),
                                request.getJobLevel()
                        )
                );
            }

            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }

    public static Specification<Job> savedBy(UUID userId) {
        return (job, query, cb) -> {
            Subquery<Integer> bookmark = query.subquery(Integer.class);
            Root<SavedJob> saved = bookmark.from(SavedJob.class);
            bookmark.select(cb.literal(1))
                    .where(cb.equal(saved.get("user").get("id"), userId),
                            cb.equal(saved.get("job").get("id"), job.get("id")));
            return cb.exists(bookmark);
        };
    }

    public static Specification<Job> orderBySalary() {
        return (root, query, cb) -> {
            if (query != null) {
                var salary = root.get("salaryMax");
                Expression<Integer> missingSalary = cb.<Integer>selectCase()
                        .when(cb.isNull(salary), 1)
                        .otherwise(0);
                query.orderBy(cb.asc(missingSalary), cb.desc(salary),
                        cb.desc(root.get("publishedAt")), cb.desc(root.get("id")));
            }
            return cb.conjunction();
        };
    }

    public static String toLikePattern(String value) {

        return "%" + value.trim()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_")
                + "%";
    }
}
