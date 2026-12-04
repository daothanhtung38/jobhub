package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateJobPreferenceMapper;
import com.jubhub.model.dto.request.*;
import com.jubhub.model.dto.response.CandidateJobPreferenceResponse;
import com.jubhub.model.entity.CandidateJobPreference;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.User;
import com.jubhub.respository.CandidateJobPreferenceRepository;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.service.interfaces.CandidateJobPreferenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CandidateJobPreferenceImpl implements CandidateJobPreferenceService {
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateJobPreferenceRepository candidateJobPreferenceRepository;
    private final CandidateJobPreferenceMapper candidateJobPreferenceMapper;

    @Override
    @Transactional
    public CandidateJobPreferenceResponse getJobPreference(User currentUser) {
        CandidateProfile profile = getOrCreateProfile(currentUser);
        CandidateJobPreference jobPreference = getOrCreatePreference(profile);
        return candidateJobPreferenceMapper.toResponse(jobPreference);
    }

    @Override
    @Transactional
    public CandidateJobPreferenceResponse updateJobPreference(User currentUser, CandidateJobPreferenceRequest request) {
        CandidateProfile profile = getOrCreateProfile(currentUser);
        CandidateJobPreference jobPreference = getOrCreatePreference(profile);

        candidateJobPreferenceMapper.updateJobTitle(request, jobPreference);
        CandidateJobPreference savedJobPreference = candidateJobPreferenceRepository.save(jobPreference);

        // Đồng bộ vị trí mong muốn sang candidate_profiles
        profile.setPreferredJobTitle(savedJobPreference.getPreferredJobTitle());
        candidateProfileRepository.save(profile);

        return candidateJobPreferenceMapper.toResponse(savedJobPreference);
    }

    @Override
    @Transactional
    public CandidateJobPreferenceResponse updateLocationPreference(User currentUser, CandidateLocationPreferenceRequest request) {
        Set<String> locations = validateAndNormalizeLocations(request.getPreferredLocations());

        CandidateProfile profile = getOrCreateProfile(currentUser);
        CandidateJobPreference locationPreference = getOrCreatePreference(profile);

        locationPreference.getPreferredLocations().clear();
        locationPreference.getPreferredLocations().addAll(locations);

        CandidateJobPreference updated = candidateJobPreferenceRepository.save(locationPreference);
        return candidateJobPreferenceMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public CandidateJobPreferenceResponse updateSalary(User currentUser, CandidateSalaryPreferenceRequest request) {
        validateSalaryRequest(request);

        CandidateProfile profile = getOrCreateProfile(currentUser);
        CandidateJobPreference salaryPreference = getOrCreatePreference(profile);

        candidateJobPreferenceMapper.updateSalary(request, salaryPreference);

        // Nếu chọn lương thỏa thuận thì xóa khoảng lương cụ thể
        if (Boolean.TRUE.equals(request.getSalaryNegotiable())) {
            salaryPreference.setExpectedSalaryMin(null);
            salaryPreference.setExpectedSalaryMax(null);
        }

        CandidateJobPreference savedSalary = candidateJobPreferenceRepository.save(salaryPreference);

        // Đồng bộ mức lương sang candidate_profiles
        profile.setExpectedSalaryMin(savedSalary.getExpectedSalaryMin());
        profile.setExpectedSalaryMax(savedSalary.getExpectedSalaryMax());
        candidateProfileRepository.save(profile);

        return candidateJobPreferenceMapper.toResponse(savedSalary);
    }

    @Override
    @Transactional
    public CandidateJobPreferenceResponse updateWorkType(User currentUser, CandidateWorkTypePreferenceRequest request) {
        validateWorkTypes(request);

        CandidateProfile profile = getOrCreateProfile(currentUser);
        CandidateJobPreference workPreference = getOrCreatePreference(profile);

        workPreference.getEmploymentTypes().clear();
        workPreference.getEmploymentTypes().addAll(request.getEmploymentTypes());

        workPreference.getWorkModes().clear();
        workPreference.getWorkModes().addAll(request.getWorkModes());

        CandidateJobPreference updated = candidateJobPreferenceRepository.save(workPreference);

        return candidateJobPreferenceMapper.toResponse(updated);
    }

    @Override
    public CandidateJobPreferenceResponse updateJobLevels(User currentUser, CandidateJobLevelPreferenceRequest request) {
        validateJobLevels(request);

        CandidateProfile profile = getOrCreateProfile(currentUser);

        CandidateJobPreference jobLevelPreference = getOrCreatePreference(profile);

        jobLevelPreference.getJobLevels().clear();

        jobLevelPreference.getJobLevels().addAll(
                request.getJobLevels()
        );

        CandidateJobPreference updated =
                candidateJobPreferenceRepository
                        .saveAndFlush(jobLevelPreference);

        return candidateJobPreferenceMapper.toResponse(updated);
    }


    // Hàm phụ
    private CandidateProfile getOrCreateProfile(User currentUser) {
        return candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> candidateProfileRepository.save(
                        CandidateProfile.builder()
                                .user(currentUser)
                                .build()
                ));
    }

    private CandidateJobPreference getOrCreatePreference(CandidateProfile profile) {
        return candidateJobPreferenceRepository.findByCandidate_Id(profile.getId())
                .orElseGet(() -> candidateJobPreferenceRepository.save(
                        CandidateJobPreference.builder()
                                .candidate(profile)
                                .build()
                ));
    }

    private Set<String> validateAndNormalizeLocations(Set<String> locations) {
        if (locations == null) {
            throw new IllegalArgumentException("Danh sách địa điểm không được null");
        }

        if (locations.size() > 20) {
            throw new IllegalArgumentException("Chỉ được chọn tối đa 20 địa điểm");
        }

        Set<String> normalizedLocations = new HashSet<>();
        for (String location : locations) {
            if (location == null || location.isBlank()) {
                throw new IllegalArgumentException("Mã địa điểm không được để trống");
            }

            String code = location.trim();
            if (code.length() > 20) {
                throw new IllegalArgumentException("Mã địa điểm không hợp lệ");
            }

            normalizedLocations.add(code);
        }

        return normalizedLocations;
    }

    private void validateSalaryRequest(CandidateSalaryPreferenceRequest request) {
        Boolean salaryNegotiable = request.getSalaryNegotiable();
        BigDecimal min = request.getExpectedSalaryMin();
        BigDecimal max = request.getExpectedSalaryMax();

        if (salaryNegotiable == null) {
            throw new IllegalArgumentException("Vui lòng chọn hình thức lương");
        }

        if (Boolean.TRUE.equals(salaryNegotiable)) {
            return;
        }

        if (min == null || max == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ mức lương tối thiểu và tối đa");
        }

        if (min.compareTo(BigDecimal.ZERO) < 0 || max.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Mức lương không được nhỏ hơn 0");
        }

        if (max.compareTo(min) < 0) {
            throw new IllegalArgumentException("Mức lương tối đa không được nhỏ hơn mức lương tối thiểu");
        }
    }

    private void validateWorkTypes(CandidateWorkTypePreferenceRequest request) {
        if (request.getEmploymentTypes() == null) {
            throw new IllegalArgumentException("Danh sách loại hình công việc không được null");
        }

        if (request.getWorkModes() == null) {
            throw new IllegalArgumentException("Danh sách mô hình làm việc không được null");
        }

        if (request.getEmploymentTypes().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Loại hình công việc không hợp lệ");
        }

        if (request.getWorkModes().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Mô hình làm việc không hợp lệ");
        }
    }

    private void validateJobLevels(
            CandidateJobLevelPreferenceRequest request
    ) {

        if (request.getJobLevels() == null) {

            throw new DuplicateResourceException(
                    "Danh sách cấp bậc không được null",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (request.getJobLevels()
                .stream()
                .anyMatch(Objects::isNull)) {

            throw new DuplicateResourceException(
                    "Cấp bậc công việc không hợp lệ",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}
