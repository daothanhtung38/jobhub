package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateLanguageMapper;
import com.jubhub.model.dto.request.CandidateLanguageCreateRequest;
import com.jubhub.model.dto.request.CandidateLanguageUpdateRequest;
import com.jubhub.model.dto.response.CandidateLanguageResponse;
import com.jubhub.model.entity.CandidateLanguage;
import com.jubhub.model.entity.CandidateLanguageId;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.Language;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.EmploymentStatus;
import com.jubhub.model.enums.ProfileVisibility;
import com.jubhub.respository.CandidateLanguageRepository;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.respository.LanguageRepository;
import com.jubhub.service.interfaces.CandidateLanguageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateLanguageServiceImpl implements CandidateLanguageService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateLanguageRepository candidateLanguageRepository;
    private final LanguageRepository languageRepository;
    private final CandidateLanguageMapper candidateLanguageMapper;

    @Override
    @Transactional
    public List<CandidateLanguageResponse> getLanguages(User currentUser) {
        CandidateProfile profile = getOrCreateProfile(currentUser);
        List<CandidateLanguage> languages = candidateLanguageRepository.findByCandidateIdOrderByCreatedAtDesc(profile.getId());
        return candidateLanguageMapper.toResponseList(languages);
    }

    @Override
    @Transactional
    public CandidateLanguageResponse addLanguage(User currentUser, CandidateLanguageCreateRequest request) {
        CandidateProfile profile = getOrCreateProfile(currentUser);

        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy ngoại ngữ với ID: " + request.getLanguageId(),
                        HttpStatus.NOT_FOUND
                ));

        CandidateLanguageId candidateLanguageId = buildCandidateLanguageId(profile.getId(), language.getId());

        if (candidateLanguageRepository.existsById(candidateLanguageId)) {
            throw new DuplicateResourceException(
                    "Ngoại ngữ '" + language.getName() + "' đã tồn tại trong hồ sơ của bạn",
                    HttpStatus.CONFLICT
            );
        }

        CandidateLanguage candidateLanguage = CandidateLanguage.builder()
                .id(candidateLanguageId)
                .candidate(profile)
                .language(language)
                .proficiencyLevel(request.getProficiencyLevel())
                .build();

        CandidateLanguage saved = candidateLanguageRepository.save(candidateLanguage);
        return candidateLanguageMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CandidateLanguageResponse updateLanguage(User currentUser, UUID languageId, CandidateLanguageUpdateRequest request) {
        CandidateProfile profile = getOrCreateProfile(currentUser);
        CandidateLanguageId candidateLanguageId = buildCandidateLanguageId(profile.getId(), languageId);

        CandidateLanguage candidateLanguage = candidateLanguageRepository.findById(candidateLanguageId)
                .orElseThrow(() -> new DuplicateResourceException(
                        "Ngoại ngữ này chưa tồn tại trong hồ sơ của bạn",
                        HttpStatus.NOT_FOUND
                ));

        candidateLanguage.setProficiencyLevel(request.getProficiencyLevel());
        CandidateLanguage updated = candidateLanguageRepository.save(candidateLanguage);

        return candidateLanguageMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteLanguage(User currentUser, UUID languageId) {
        CandidateProfile profile = getOrCreateProfile(currentUser);
        CandidateLanguageId candidateLanguageId = buildCandidateLanguageId(profile.getId(), languageId);

        if (!candidateLanguageRepository.existsById(candidateLanguageId)) {
            throw new DuplicateResourceException(
                    "Ngoại ngữ này không tồn tại trong hồ sơ của bạn",
                    HttpStatus.NOT_FOUND
            );
        }

        candidateLanguageRepository.deleteById(candidateLanguageId);
    }

    private CandidateProfile getOrCreateProfile(User currentUser) {
        return candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> candidateProfileRepository.save(
                        CandidateProfile.builder()
                                .user(currentUser)
                                .yearsOfExperience(BigDecimal.ZERO)
                                .employmentStatus(EmploymentStatus.OPEN_TO_WORK)
                                .isSearchable(false)
                                .profileVisibility(ProfileVisibility.PRIVATE)
                                .build()
                ));
    }

    private CandidateLanguageId buildCandidateLanguageId(UUID candidateId, UUID languageId) {
        return CandidateLanguageId.builder()
                .candidateId(candidateId)
                .languageId(languageId)
                .build();
    }
}
