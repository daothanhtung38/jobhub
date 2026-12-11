package com.jubhub.respository;

import com.jubhub.model.entity.Company;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository extends JpaRepository<Company, UUID> {
    @EntityGraph(attributePaths = "industry")
    Optional<Company> findByIdAndVerifiedTrue(UUID id);

    @EntityGraph(attributePaths = "industry")
    Page<Company> findByVerifiedTrueAndNameContainingIgnoreCase(String name, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Company> findForUpdateById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Company> findForUpdateByTaxCode(String taxCode);

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Company> findForPostingByIdAndVerifiedTrue(UUID id);
}
