package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.CandidateCertificationRequest;
import com.jubhub.model.dto.response.CandidateCertificationResponse;
import com.jubhub.model.dto.response.CandidateEducationResponse;
import com.jubhub.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface CandidateCertificationService {
    CandidateCertificationResponse createCandidateCertification(User currentUser, CandidateCertificationRequest request);

    List<CandidateCertificationResponse> getMyCandidateCertification(User currentUser);

    CandidateCertificationResponse getCertificationById(User currentUser, UUID certificationId);

    CandidateCertificationResponse updateCertification(User currentUser, UUID certificationId, CandidateCertificationRequest request);

    void deleteCertification(User currentUser, UUID certificationId);
}
