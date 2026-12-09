package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.CandidateCvCreateRequest;
import com.jubhub.model.dto.request.CandidateCvSkillsUpdateRequest;
import com.jubhub.model.dto.response.CandidateCvResponse;
import com.jubhub.model.entity.User;

import java.util.UUID;

public interface CandidateCvService {
    CandidateCvResponse createOnlineCv(User currentUser, CandidateCvCreateRequest request);

    CandidateCvResponse getOnlineCv(User currentUser, UUID cvId);

    CandidateCvResponse updateCvSkills(User currentUser, UUID cvId, CandidateCvSkillsUpdateRequest request);
}
