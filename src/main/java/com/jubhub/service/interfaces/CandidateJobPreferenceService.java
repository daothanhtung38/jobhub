package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.*;
import com.jubhub.model.dto.response.CandidateJobPreferenceResponse;
import com.jubhub.model.entity.User;

public interface CandidateJobPreferenceService {
    CandidateJobPreferenceResponse getJobPreference(User currentUser);

    CandidateJobPreferenceResponse updateJobPreference(User currentUser, CandidateJobPreferenceRequest request);

    CandidateJobPreferenceResponse updateLocationPreference(User currentUser, CandidateLocationPreferenceRequest request);

    CandidateJobPreferenceResponse updateSalary(User currentUser, CandidateSalaryPreferenceRequest request);

    CandidateJobPreferenceResponse updateWorkType(User currentUser, CandidateWorkTypePreferenceRequest request);

    CandidateJobPreferenceResponse updateJobLevels(
            User currentUser,
            CandidateJobLevelPreferenceRequest request
    );
}
