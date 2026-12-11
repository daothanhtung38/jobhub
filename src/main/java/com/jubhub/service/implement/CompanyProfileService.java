package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.JobMapper;
import com.jubhub.model.dto.request.CompanyBranchRequest;
import com.jubhub.model.dto.request.CompanyHeadquartersRequest;
import com.jubhub.model.dto.request.CompanyProfileUpdateRequest;
import com.jubhub.model.dto.response.CompanyBranchResponse;
import com.jubhub.model.dto.response.CompanyManagementResponse;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.CompanyBranch;
import com.jubhub.model.entity.Industry;
import com.jubhub.respository.CompanyBranchRepository;
import com.jubhub.respository.IndustryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyProfileService {
    private final CompanyRecruiterService access;
    private final CompanyBranchRepository branches;
    private final IndustryRepository industries;
    private final JobMapper jobMapper;

    @Transactional(readOnly = true)
    public CompanyManagementResponse profile(UUID companyId, UUID managerId) {
        return toProfile(access.requireManagedCompany(companyId, managerId));
    }

    @Transactional
    public CompanyManagementResponse updateProfile(UUID companyId, UUID managerId, CompanyProfileUpdateRequest request) {
        Company company = access.lockManagedCompany(companyId, managerId);
        Industry industry = request.industryId() == null ? null : industries.findById(request.industryId())
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy lĩnh vực", HttpStatus.NOT_FOUND));
        company.setLogoUrl(clean(request.logoUrl()));
        company.setCoverUrl(clean(request.coverUrl()));
        company.setDescription(clean(request.description()));
        company.setIndustry(industry);
        company.setWebsite(clean(request.website()));
        company.setContactEmail(clean(request.contactEmail()));
        return toProfile(company);
    }

    @Transactional
    public CompanyManagementResponse updateHeadquarters(UUID companyId, UUID managerId, CompanyHeadquartersRequest request) {
        Company company = access.lockManagedCompany(companyId, managerId);
        company.setAddress(request.address().strip());
        return toProfile(company);
    }

    @Transactional
    public CompanyBranchResponse addBranch(UUID companyId, UUID managerId, CompanyBranchRequest request) {
        Company company = access.lockManagedCompany(companyId, managerId);
        CompanyBranch branch = CompanyBranch.builder().company(company).build();
        applyBranchInfo(branch, request);
        return CompanyBranchResponse.from(branches.save(branch));
    }

    @Transactional
    public CompanyBranchResponse updateBranch(UUID companyId, UUID managerId, UUID branchId, CompanyBranchRequest request) {
        access.lockManagedCompany(companyId, managerId);
        CompanyBranch branch = findBranch(companyId, branchId);
        applyBranchInfo(branch, request);
        return CompanyBranchResponse.from(branch);
    }

    @Transactional
    public void removeBranch(UUID companyId, UUID managerId, UUID branchId) {
        access.lockManagedCompany(companyId, managerId);
        branches.delete(findBranch(companyId, branchId));
    }

    private void applyBranchInfo(CompanyBranch branch, CompanyBranchRequest request) {
        branch.setName(request.name().strip());
        branch.setAddress(request.address().strip());
        branch.setProvinceCode(clean(request.provinceCode()));
    }

    private CompanyBranch findBranch(UUID companyId, UUID branchId) {
        return branches.findByIdAndCompany_Id(branchId, companyId)
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy chi nhánh", HttpStatus.NOT_FOUND));
    }

    private CompanyManagementResponse toProfile(Company company) {
        return new CompanyManagementResponse(jobMapper.toCompanyDetailResponse(company), company.getTaxCode(),
                company.getContactEmail(), branches.findByCompany_IdOrderByNameAscIdAsc(company.getId())
                        .stream().map(CompanyBranchResponse::from).toList());
    }

    private String clean(String input) {
        return StringUtils.hasText(input) ? input.strip() : null;
    }
}
