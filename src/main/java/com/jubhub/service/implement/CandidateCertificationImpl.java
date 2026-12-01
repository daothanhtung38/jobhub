package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateCertificationMapper;
import com.jubhub.model.dto.request.CandidateCertificationRequest;
import com.jubhub.model.dto.response.CandidateCertificationResponse;
import com.jubhub.model.dto.response.CandidateEducationResponse;
import com.jubhub.model.entity.CandidateCertification;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.User;
import com.jubhub.respository.CandidateCertificationRepository;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.service.interfaces.CandidateCertificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateCertificationImpl implements CandidateCertificationService {
    private final CandidateCertificationRepository
            candidateCertificationRepository;

    private final CandidateProfileRepository
            candidateProfileRepository;

    private final CandidateCertificationMapper
            candidateCertificationMapper;

    @Override
    public CandidateCertificationResponse createCandidateCertification(User currentUser, CandidateCertificationRequest request) {
        validateRequest(request);
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });

        CandidateCertification certification = candidateCertificationMapper.toEntity(request);

        certification.setCandidate(profile);

        CandidateCertification savedCertification = candidateCertificationRepository.save(certification);

        return candidateCertificationMapper.toResponse(savedCertification);
    }

    @Override
    public List<CandidateCertificationResponse> getMyCandidateCertification(User currentUser) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });

        List<CandidateCertification> certifications = candidateCertificationRepository.findByCandidate_IdOrderByIssuedAtDesc(profile.getId());

        return candidateCertificationMapper.toResponseList(certifications);
    }

    @Override
    public CandidateCertificationResponse getCertificationById(User currentUser, UUID certificationId) {
        CandidateCertification certification = getOwnedCertification(currentUser, certificationId);
        return candidateCertificationMapper.toResponse(certification);
    }

    @Override
    public CandidateCertificationResponse updateCertification(User currentUser, UUID certificationId, CandidateCertificationRequest request) {
        validateRequest(request);
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });

        // Tìm kiếm chứng chỉ cần cập nhật
        CandidateCertification certification = candidateCertificationRepository.findByIdAndCandidate_Id(certificationId, profile.getId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy chứng chỉ cần cập nhật", HttpStatus.NOT_FOUND
                ));

        candidateCertificationMapper.updateEntityFromRequest(request, certification);

        CandidateCertification saved = candidateCertificationRepository.save(certification);
        return candidateCertificationMapper.toResponse(saved);
    }

    @Override
    public void deleteCertification(User currentUser, UUID certificationId) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });

        // Tìm kiếm chứng chỉ cần cập nhật
        CandidateCertification certification = candidateCertificationRepository.findByIdAndCandidate_Id(certificationId, profile.getId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy chứng chỉ cần cập nhật", HttpStatus.NOT_FOUND
                ));
        candidateCertificationRepository.delete(certification);
    }

    private void validateRequest(
            CandidateCertificationRequest request
    ) {
        // Kiểm tra ngày cấp
        if (request.getIssuedAt() == null) {
            throw new DuplicateResourceException(
                    "Ngày cấp chứng chỉ không được để trống",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Kiểm tra ngày hết hạn
        if (request.getExpiresAt() != null
                && request.getExpiresAt()
                .isBefore(request.getIssuedAt())) {

            throw new DuplicateResourceException(
                    "Ngày hết hạn không được nhỏ hơn ngày cấp chứng chỉ",
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    private CandidateProfile getCandidateProfile(User currentUser) {

        return candidateProfileRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy hồ sơ ứng viên",
                        HttpStatus.NOT_FOUND
                ));
    }

    private CandidateCertification getOwnedCertification(
            User currentUser,
            UUID id
    ) {
        // Tìm hồ sơ ứng viên
        CandidateProfile profile =
                getCandidateProfile(currentUser);

        // Tìm chứng chỉ thuộc hồ sơ ứng viên
        return candidateCertificationRepository
                .findByIdAndCandidate_Id(id, profile.getId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy chứng chỉ có id " + id,
                        HttpStatus.NOT_FOUND
                ));
    }
}
