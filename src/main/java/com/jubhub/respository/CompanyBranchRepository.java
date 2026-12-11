package com.jubhub.respository;

import com.jubhub.model.entity.CompanyBranch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyBranchRepository extends JpaRepository<CompanyBranch, UUID> {
    List<CompanyBranch> findByCompany_IdOrderByNameAscIdAsc(UUID companyId);

    Optional<CompanyBranch> findByIdAndCompany_Id(UUID id, UUID companyId);
}
