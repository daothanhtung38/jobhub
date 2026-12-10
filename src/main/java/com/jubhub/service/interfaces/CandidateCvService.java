package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.CandidateCvCreateRequest;
import com.jubhub.model.dto.request.CandidateCvSkillsUpdateRequest;
import com.jubhub.model.dto.response.CandidateCvDownload;
import com.jubhub.model.dto.response.CandidateCvPrivacyResponse;
import com.jubhub.model.dto.response.CandidateCvResponse;
import com.jubhub.model.dto.response.CandidateCvSummaryResponse;
import com.jubhub.model.dto.response.RecruiterCvSummaryResponse;
import com.jubhub.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface CandidateCvService {
    CandidateCvResponse createOnlineCv(User currentUser, CandidateCvCreateRequest request);

    CandidateCvResponse getOnlineCv(User currentUser, UUID cvId);

    CandidateCvResponse updateCvSkills(User currentUser, UUID cvId, CandidateCvSkillsUpdateRequest request);

    CandidateCvSummaryResponse uploadPdf(User currentUser, MultipartFile file, String title, String targetPosition);

    List<CandidateCvSummaryResponse> getCandidateCvs(User currentUser, String targetPosition);

    CandidateCvSummaryResponse updateTargetPosition(User currentUser, UUID cvId, String targetPosition);

    CandidateCvPrivacyResponse getPrivacy(User currentUser, UUID cvId);

    CandidateCvPrivacyResponse updatePrivacy(User currentUser, UUID cvId, boolean searchable);

    CandidateCvDownload downloadPdf(User currentUser, UUID cvId);

    Page<RecruiterCvSummaryResponse> getRecruiterVisibleCvs(int page, int size);

    CandidateCvResponse getRecruiterVisibleOnlineCv(UUID cvId);

    CandidateCvDownload downloadRecruiterVisiblePdf(UUID cvId);
}
