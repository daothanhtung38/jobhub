package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.CandidateLanguageCreateRequest;
import com.jubhub.model.dto.request.CandidateLanguageUpdateRequest;
import com.jubhub.model.dto.response.CandidateLanguageResponse;
import com.jubhub.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface CandidateLanguageService {

    List<CandidateLanguageResponse> getLanguages(User currentUser);

    CandidateLanguageResponse addLanguage(User currentUser, CandidateLanguageCreateRequest request);

    CandidateLanguageResponse updateLanguage(User currentUser, UUID languageId, CandidateLanguageUpdateRequest request);

    void deleteLanguage(User currentUser, UUID languageId);
}
