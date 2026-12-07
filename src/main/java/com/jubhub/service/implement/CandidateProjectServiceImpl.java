package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateProjectMapper;
import com.jubhub.model.dto.request.CandidateEmploymentStatusRequest;
import com.jubhub.model.dto.request.CandidateProjectRequest;
import com.jubhub.model.dto.response.CandidateEmploymentStatusResponse;
import com.jubhub.model.dto.response.CandidateProjectResponse;
import com.jubhub.model.entity.CandidateExperience;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.CandidateProject;
import com.jubhub.model.entity.User;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.respository.CandidateProjectRepository;
import com.jubhub.service.interfaces.CandidateProjectService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateProjectServiceImpl implements CandidateProjectService {
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateProjectRepository candidateProjectRepository;
    private final CandidateProjectMapper candidateProjectMapper;
    @Override
    public CandidateProjectResponse createCandidateProject(User currentUser, CandidateProjectRequest request) {
        validateRequest(request);

        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });

        CandidateProject project = candidateProjectMapper.toEntity(request);

        // Gán hồ sơ cho ứng viên
        project.setCandidate(profile);

        CandidateProject savedCandidateProject = candidateProjectRepository.save(project);

        return candidateProjectMapper.toResponse(savedCandidateProject);
    }

    @Override
    public List<CandidateProjectResponse> getAllCandidateProject(User currentUser) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });
        List<CandidateProject> projects =  candidateProjectRepository.findByCandidateIdOrderByStartDateDesc(profile.getId());
        return candidateProjectMapper.toListResponse(projects);
    }

    @Override
    public CandidateProjectResponse getCandidateProjectById(User currentUser, UUID id) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });
        CandidateProject project =
                candidateProjectRepository
                        .findByIdAndCandidateId(id, profile.getId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Không tìm thấy dự án"
                        ));

        return candidateProjectMapper.toResponse(project);
    }

    @Override
    public CandidateProjectResponse updateCandidateProject(User currentUser, CandidateProjectRequest request, UUID id) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });

        // Tìm project cần cập nhật
        CandidateProject project = candidateProjectRepository.findByIdAndCandidateId(id, profile.getId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy dự án cân cập nhật", HttpStatus.NOT_FOUND
                ));

        candidateProjectMapper.updateEntityFromRequest(request, project);
        CandidateProject saveProject = candidateProjectRepository.save(project);
        return candidateProjectMapper.toResponse(saveProject);
    }

    @Override
    public void deleteCandidateProject(User currentUser, UUID id) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    CandidateProfile newCandidateProfile = CandidateProfile.builder()
                            .user(currentUser)
                            .build();
                    return candidateProfileRepository.save(newCandidateProfile);
                });

        // Tìm project cần cập nhật
        CandidateProject project = candidateProjectRepository.findByIdAndCandidateId(id, profile.getId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy dự án cân cập nhật", HttpStatus.NOT_FOUND
                ));

        candidateProjectRepository.delete(project);
    }



    private void validateRequest(
            CandidateProjectRequest request
    ) {

        boolean isCurrent = Boolean.TRUE.equals(
                request.getIsCurrent()
        );

        // Kiểm tra ngày bắt đầu
        if (request.getStartDate() == null) {

            throw new DuplicateResourceException(
                    "Ngày bắt đầu không được để trống",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Dự án đang thực hiện không có ngày kết thúc
        if (isCurrent && request.getEndDate() != null) {

            throw new DuplicateResourceException(
                    "Dự án đang thực hiện không được có ngày kết thúc",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Dự án đã hoàn thành phải có ngày kết thúc
        if (!isCurrent && request.getEndDate() == null) {

            throw new DuplicateResourceException(
                    "Vui lòng nhập ngày kết thúc dự án",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Ngày kết thúc không được nhỏ hơn ngày bắt đầu
        if (request.getEndDate() != null
                && request.getEndDate()
                .isBefore(request.getStartDate())) {

            throw new DuplicateResourceException(
                    "Ngày kết thúc không được nhỏ hơn ngày bắt đầu",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}
