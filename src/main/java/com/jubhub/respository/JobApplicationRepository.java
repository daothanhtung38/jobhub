package com.jubhub.respository;

import com.jubhub.model.entity.JobApplication;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface JobApplicationRepository extends JpaRepository<JobApplication, UUID> {
    String RECRUITER_APPLICATIONS = """
            select a from JobApplication a
            where exists (
                select 1 from CompanyRecruiter r
                where r.companyId = a.company.id and r.recruiterId = :recruiterId
            )
            """;

    boolean existsByApplicant_IdAndJob_Id(UUID applicantId, UUID jobId);

    long countByJob_Id(UUID jobId);

    boolean existsByJob_Id(UUID jobId);

    Page<JobApplication> findByApplicant_Id(UUID applicantId, Pageable pageable);

    Optional<JobApplication> findByIdAndApplicant_Id(UUID id, UUID applicantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<JobApplication> findForUpdateByIdAndApplicant_Id(UUID id, UUID applicantId);

    @Query(RECRUITER_APPLICATIONS)
    Page<JobApplication> findForRecruiter(@Param("recruiterId") UUID recruiterId, Pageable pageable);

    @Query(RECRUITER_APPLICATIONS + " and a.id = :id")
    Optional<JobApplication> findOneForRecruiter(@Param("id") UUID id, @Param("recruiterId") UUID recruiterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(RECRUITER_APPLICATIONS + " and a.id = :id")
    Optional<JobApplication> findForRecruiterUpdate(@Param("id") UUID id, @Param("recruiterId") UUID recruiterId);
}
