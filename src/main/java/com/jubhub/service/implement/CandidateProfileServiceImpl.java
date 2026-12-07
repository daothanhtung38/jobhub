package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateProfileMapper;
import com.jubhub.model.dto.request.CandidateEmploymentStatusRequest;
import com.jubhub.model.dto.request.CandidateProfileVisibilityRequest;
import com.jubhub.model.dto.request.CandidateSearchabilityRequest;
import com.jubhub.model.dto.response.CandidateEmploymentStatusResponse;
import com.jubhub.model.dto.response.CandidateProfileVisibilityResponse;
import com.jubhub.model.dto.response.CandidateSearchabilityResponse;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.User;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.service.interfaces.CandidateProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CandidateProfileServiceImpl implements CandidateProfileService {
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateProfileMapper candidateProfileMapper;
    @Override
    public CandidateEmploymentStatusResponse updateEmploymentStatus(User currentUser, CandidateEmploymentStatusRequest request) {
        if (request.getEmploymentStatus() == null) {
            throw new DuplicateResourceException(
                    "Trạng thái tìm việc không được để trống",
                    HttpStatus.BAD_REQUEST
            );
        }

        CandidateProfile profile = candidateProfileRepository
                .findByUserId(currentUser.getId())
                .orElseGet(() -> {

                    CandidateProfile newProfile =
                            CandidateProfile.builder()
                                    .user(currentUser)
                                    .build();

                    return candidateProfileRepository.save(newProfile);
                });

        candidateProfileMapper.updateEmploymentStatus(request, profile);

        CandidateProfile saved = candidateProfileRepository.save(profile);
        return candidateProfileMapper.toEmploymentStatusResponse(saved);
    }

    @Override
    public CandidateSearchabilityResponse updateSearchability(User currentUser, CandidateSearchabilityRequest request) {

        if (request.getIsSearchable() == null) {
            throw new DuplicateResourceException(
                    "Trạng thái cho phép tìm kiếm không hợp lệ", HttpStatus.NOT_FOUND
            );
        }

        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newProfile);
                });

        candidateProfileMapper.updateSearchability(request, profile);

        CandidateProfile saved = candidateProfileRepository.save(profile);

        return candidateProfileMapper.toSearchabilityResponse(saved);

    }

    @Override
    public CandidateProfileVisibilityResponse updateVisibility(User currentUser, CandidateProfileVisibilityRequest request) {

        if (request.getProfileVisibility() == null) {
            throw new DuplicateResourceException(
                    "Quyền hiển thị hồ sơ không hợp lệ", HttpStatus.BAD_REQUEST
            );
        }

        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newProfile);
                });

        candidateProfileMapper.updateVisibility(request, profile);

        CandidateProfile saved = candidateProfileRepository.save(profile);
        return candidateProfileMapper.toVisibilityResponse(saved);
    }
}
