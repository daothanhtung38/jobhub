package com.jubhub.model.dto.response;

import java.util.List;

public record CompanyManagementResponse(CompanyDetailResponse company, String taxCode, String contactEmail,
                                        List<CompanyBranchResponse> branches) {
}
