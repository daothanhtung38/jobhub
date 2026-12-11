package com.jubhub.model.dto.response;

import java.util.List;

public record CompanyPageResponse(CompanyDetailResponse company, List<CompanyBranchResponse> branches,
                                  PageResponse<JobSummaryResponse> jobs) {
}
