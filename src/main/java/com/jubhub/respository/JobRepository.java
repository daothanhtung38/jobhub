package com.jubhub.respository;

import com.jubhub.model.entity.Job;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID>, JpaSpecificationExecutor<Job> {
    @Override
    @EntityGraph(attributePaths = {"company", "industry"})
    Page<Job> findAll(Specification<Job> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"company", "industry"})
    Page<Job> findAll(Specification<Job> spec, Specification<Job> countSpec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"company", "industry"})
    Optional<Job> findOne(Specification<Job> spec);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select job from Job job join fetch job.company where job.id = :id")
    Optional<Job> findForApplication(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Job> findForUpdateByIdAndCompany_Id(UUID id, UUID companyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Job> findForReviewById(UUID id);

    Optional<Job> findByIdAndCompany_Id(UUID id, UUID companyId);

    @Modifying
    @Query(value = """
            INSERT INTO job_view_counters (job_id, view_count) VALUES (:jobId, 1)
            ON CONFLICT (job_id) DO UPDATE SET view_count = job_view_counters.view_count + 1
            """, nativeQuery = true)
    void incrementViewCount(@Param("jobId") UUID jobId);

    @Query(value = "SELECT COALESCE((SELECT view_count FROM job_view_counters WHERE job_id = :jobId), 0)",
            nativeQuery = true)
    long viewCount(@Param("jobId") UUID jobId);
}
