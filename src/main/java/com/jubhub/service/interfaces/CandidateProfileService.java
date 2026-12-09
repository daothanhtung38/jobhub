package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.CandidateEmploymentStatusRequest;
import com.jubhub.model.dto.request.CandidateProfileVisibilityRequest;
import com.jubhub.model.dto.request.CandidateSearchabilityRequest;
import com.jubhub.model.dto.response.CandidateEmploymentStatusResponse;
import com.jubhub.model.dto.response.CandidateProfileCompletionResponse;
import com.jubhub.model.dto.response.CandidateProfileOverviewResponse;
import com.jubhub.model.dto.response.CandidateProfilePreviewResponse;
import com.jubhub.model.dto.response.CandidateProfileVisibilityResponse;
import com.jubhub.model.dto.response.CandidateSearchabilityResponse;
import com.jubhub.model.entity.User;

public interface CandidateProfileService {
    CandidateEmploymentStatusResponse updateEmploymentStatus(
            User currentUser,
            CandidateEmploymentStatusRequest request
    );

    CandidateSearchabilityResponse updateSearchability(
            User currentUser,
            CandidateSearchabilityRequest request
    );

    CandidateProfileVisibilityResponse updateVisibility(
            User currentUser,
            CandidateProfileVisibilityRequest request
    );

    CandidateProfileOverviewResponse getProfileOverview(
            User currentUser
    );

    CandidateProfileCompletionResponse getProfileCompletion(User currentUser);

    CandidateProfilePreviewResponse getProfilePreview(User currentUser);
}
