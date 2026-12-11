package com.jubhub.respository;

import com.jubhub.model.entity.CompanyReviewRequest;
import com.jubhub.model.enums.CompanyReviewStatus;
import com.jubhub.model.enums.CompanyReviewType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface CompanyReviewRequestRepository extends JpaRepository<CompanyReviewRequest, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CompanyReviewRequest> findForUpdateById(UUID id);

    Optional<CompanyReviewRequest> findFirstByCompany_IdAndTypeOrderByCreatedAtDesc(
            UUID companyId, CompanyReviewType type);

    boolean existsByCompany_IdAndRecruiter_IdAndStatus(UUID companyId, UUID recruiterId, CompanyReviewStatus status);

    @EntityGraph(attributePaths = {"company", "recruiter"})
    Page<CompanyReviewRequest> findByRecruiter_Id(UUID recruiterId, Pageable pageable);

    @EntityGraph(attributePaths = {"company", "recruiter"})
    Page<CompanyReviewRequest> findByStatus(CompanyReviewStatus status, Pageable pageable);

    Optional<CompanyReviewRequest> findByIdAndRecruiter_Id(UUID id, UUID recruiterId);
}
