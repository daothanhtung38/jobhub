package com.jubhub.model.dto.response;

import com.jubhub.model.entity.CompanyBranch;

import java.util.UUID;

public record CompanyBranchResponse(UUID id, String name, String address, String provinceCode) {
    public static CompanyBranchResponse from(CompanyBranch branch) {
        return new CompanyBranchResponse(branch.getId(), branch.getName(), branch.getAddress(), branch.getProvinceCode());
    }
}
