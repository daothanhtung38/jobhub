package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.JobSearchRequest;
import com.jubhub.model.dto.response.CompanyDetailResponse;
import com.jubhub.model.dto.response.CompanyPageResponse;
import com.jubhub.model.dto.response.JobDetailResponse;
import com.jubhub.model.dto.response.JobSummaryResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.entity.User;

import java.util.UUID;

public interface IJobService {
    PageResponse<JobSummaryResponse> searchJobs(User currentUser, JobSearchRequest request);

    JobDetailResponse getJobDetail(User currentUser, UUID jobId);

    CompanyDetailResponse getCompanyDetail(UUID companyId);

    CompanyPageResponse getCompanyPage(UUID companyId, User candidate, int page, int size);

    void saveJob(User currentUser, UUID jobId);

    void unsaveJob(User currentUser, UUID jobId);

    PageResponse<JobSummaryResponse> getSavedJobs(User currentUser, JobSearchRequest request);
}
