package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.*;
import com.jubhub.model.dto.request.CandidateEmploymentStatusRequest;
import com.jubhub.model.dto.request.CandidateProfileVisibilityRequest;
import com.jubhub.model.dto.request.CandidateSearchabilityRequest;
import com.jubhub.model.dto.response.*;
import com.jubhub.model.dto.response.CandidateProfileCompletionResponse.MissingItem;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.User;
import com.jubhub.respository.*;
import com.jubhub.service.interfaces.CandidateProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateProfileServiceImpl implements CandidateProfileService {
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateProfileMapper candidateProfileMapper;
    private final CandidateEducationRepository candidateEducationRepository;

    private final CandidateExperiencesRepository candidateExperienceRepository;

    private final CandidateSkillRepository candidateSkillRepository;

    private final CandidateProjectRepository candidateProjectRepository;

    private final CandidateCertificationRepository candidateCertificationRepository;

    private final CandidateLanguageRepository candidateLanguageRepository;

    private final CandidateJobPreferenceRepository candidateJobPreferenceRepository;

    private final CandidateEducationMapper candidateEducationMapper;

    private final CandidateExperiencesMapper candidateExperienceMapper;

    private final CandidateSkillMapper candidateSkillMapper;

    private final CandidateProjectMapper candidateProjectMapper;

    private final CandidateCertificationMapper candidateCertificationMapper;

    private final CandidateLanguageMapper candidateLanguageMapper;

    private final CandidateJobPreferenceMapper candidateJobPreferenceMapper;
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

    @Override
    @Transactional(readOnly = true)
    public CandidateProfileOverviewResponse getProfileOverview(User currentUser) {
        CandidateProfile profile = getProfile(currentUser);
        CandidateProfileOverviewResponse overview = loadOverview(profile);
        CandidateProfileCompletionResponse completion = assessCompletion(profile, overview);
        overview.setCompletionPercentage(completion.completionPercentage());
        overview.setMissingItems(completion.missingItems());
        return overview;
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateProfileCompletionResponse getProfileCompletion(User currentUser) {
        CandidateProfile profile = getProfile(currentUser);
        return assessCompletion(profile, loadOverview(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateProfilePreviewResponse getProfilePreview(User currentUser) {
        CandidateProfile profile = getProfile(currentUser);
        CandidateProfileOverviewResponse overview = loadOverview(profile);
        CandidatePersonalInfoResponse personalInfo = overview.getPersonalInfo();

        return CandidateProfilePreviewResponse.builder()
                .id(overview.getId())
                .fullName(personalInfo.getFullName())
                .avatarUrl(personalInfo.getAvatarUrl())
                .headline(personalInfo.getHeadline())
                .summary(personalInfo.getSummary())
                .provinceCode(personalInfo.getProvinceCode())
                .yearsOfExperience(personalInfo.getYearsOfExperience())
                .employmentStatus(profile.getEmploymentStatus())
                .educations(overview.getEducations())
                .experiences(overview.getExperiences())
                .skills(overview.getSkills())
                .projects(overview.getProjects())
                .certifications(overview.getCertifications())
                .languages(overview.getLanguages())
                .jobPreference(previewJobPreference(profile, overview.getJobPreference()))
                .build();
    }

    private CandidateProfile getProfile(User currentUser) {
        return candidateProfileRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy hồ sơ ứng viên",
                        HttpStatus.NOT_FOUND
                ));

    }

    private CandidateProfileOverviewResponse loadOverview(CandidateProfile profile) {
        UUID candidateId = profile.getId();


        // Bước 2: Thông tin cá nhân
        CandidatePersonalInfoResponse personalInfo =
                candidateProfileMapper
                        .toPersonalInfoResponse(profile);


        // Bước 3: Học vấn
        List<CandidateEducationResponse> educations =
                candidateEducationMapper.toResponseList(
                        candidateEducationRepository
                                .findByCandidateIdOrderByStartDateDesc(candidateId)
                );


        // Bước 4: Kinh nghiệm
        List<CandidateExperiencesResponse> experiences =
                candidateExperienceMapper.toListResponse(
                        candidateExperienceRepository
                                .findByCandidateId(candidateId)
                );


        // Bước 5: Kỹ năng
        List<CandidateSkillResponse> skills =
                candidateSkillRepository
                        .findByCandidate_IdOrderBySkill_NameAsc(
                                candidateId
                        )
                        .stream()
                        .map(candidateSkillMapper::toResponse)
                        .toList();


        // Bước 6: Dự án cá nhân
        List<CandidateProjectResponse> projects =
                candidateProjectMapper.toListResponse(
                        candidateProjectRepository
                                .findByCandidateIdOrderByStartDateDesc(
                                        candidateId
                                )
                );


        // Bước 7: Chứng chỉ
        List<CandidateCertificationResponse> certifications =
                candidateCertificationMapper.toResponseList(
                        candidateCertificationRepository
                                .findByCandidate_IdOrderByIssuedAtDesc(
                                        candidateId
                                )
                );


        // Bước 8: Ngoại ngữ
        List<CandidateLanguageResponse> languages =
                candidateLanguageMapper.toResponseList(
                        candidateLanguageRepository
                                .findByCandidate_IdOrderByLanguage_NameAsc(
                                        candidateId
                                )
                );


        // Bước 9: Mong muốn công việc
        CandidateJobPreferenceResponse jobPreference =
                candidateJobPreferenceRepository
                        .findByCandidate_Id(candidateId)
                        .map(candidateJobPreferenceMapper::toResponse)
                        .orElse(null);


        // Bước 10: Quyền riêng tư
        CandidatePrivacySettingsResponse privacySettings =
                candidateProfileMapper
                        .toPrivacySettingsResponse(profile);


        // Bước 11: Tổng hợp Response
        return CandidateProfileOverviewResponse.builder()
                .id(candidateId)
                .personalInfo(personalInfo)
                .educations(educations)
                .experiences(experiences)
                .skills(skills)
                .projects(projects)
                .certifications(certifications)
                .languages(languages)
                .jobPreference(jobPreference)
                .privacySettings(privacySettings)
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private CandidateProfileCompletionResponse assessCompletion(
            CandidateProfile profile, CandidateProfileOverviewResponse overview) {
        CandidatePersonalInfoResponse personalInfo = overview.getPersonalInfo();
        boolean hasCareerHistory = !overview.getEducations().isEmpty()
                || !overview.getExperiences().isEmpty()
                || !overview.getProjects().isEmpty()
                || !overview.getCertifications().isEmpty();

        List<CompletionCriterion> criteria = List.of(
                new CompletionCriterion("fullName", "Họ và tên", StringUtils.hasText(personalInfo.getFullName())),
                new CompletionCriterion("email", "Email", StringUtils.hasText(personalInfo.getEmail())),
                new CompletionCriterion("avatarUrl", "Ảnh đại diện", StringUtils.hasText(personalInfo.getAvatarUrl())),
                new CompletionCriterion("phone", "Số điện thoại", StringUtils.hasText(personalInfo.getPhone())),
                new CompletionCriterion("headline", "Tiêu đề hồ sơ", StringUtils.hasText(personalInfo.getHeadline())),
                new CompletionCriterion("summary", "Giới thiệu", StringUtils.hasText(personalInfo.getSummary())),
                new CompletionCriterion("location", "Địa điểm",
                        StringUtils.hasText(personalInfo.getAddress()) || StringUtils.hasText(personalInfo.getProvinceCode())),
                new CompletionCriterion("skills", "Kỹ năng", !overview.getSkills().isEmpty()),
                new CompletionCriterion("careerHistory", "Học vấn, kinh nghiệm, dự án hoặc chứng chỉ", hasCareerHistory),
                new CompletionCriterion("jobPreference", "Mong muốn công việc",
                        hasJobPreference(profile, overview.getJobPreference()))
        );

        List<MissingItem> missingItems = criteria.stream()
                .filter(criterion -> !criterion.completed())
                .map(criterion -> new MissingItem(criterion.code(), criterion.label()))
                .toList();
        int completed = criteria.size() - missingItems.size();
        int completionPercentage = Math.round(100f * completed / criteria.size());
        return new CandidateProfileCompletionResponse(completionPercentage, missingItems);
    }

    private CandidateJobPreferenceResponse previewJobPreference(
            CandidateProfile profile, CandidateJobPreferenceResponse preference) {
        if (!hasJobPreference(profile, preference)) {
            return null;
        }

        if (preference == null) {
            preference = CandidateJobPreferenceResponse.builder()
                    .preferredLocations(Set.of())
                    .employmentTypes(Set.of())
                    .workModes(Set.of())
                    .jobLevels(Set.of())
                    .build();
        }

        if (!StringUtils.hasText(preference.getPreferredJobTitle())) {
            preference.setPreferredJobTitle(profile.getPreferredJobTitle());
        }
        if (!Boolean.TRUE.equals(preference.getSalaryNegotiable())
                && preference.getExpectedSalaryMin() == null && preference.getExpectedSalaryMax() == null) {
            preference.setExpectedSalaryMin(profile.getExpectedSalaryMin());
            preference.setExpectedSalaryMax(profile.getExpectedSalaryMax());
        }
        return preference;
    }

    private boolean hasJobPreference(CandidateProfile profile, CandidateJobPreferenceResponse preference) {
        boolean hasProfilePreference = StringUtils.hasText(profile.getPreferredJobTitle())
                || profile.getExpectedSalaryMin() != null
                || profile.getExpectedSalaryMax() != null;

        return hasProfilePreference || (preference != null && (
                StringUtils.hasText(preference.getPreferredJobTitle())
                        || preference.getExpectedSalaryMin() != null
                        || preference.getExpectedSalaryMax() != null
                        || Boolean.TRUE.equals(preference.getSalaryNegotiable())
                        || !CollectionUtils.isEmpty(preference.getPreferredLocations())
                        || !CollectionUtils.isEmpty(preference.getEmploymentTypes())
                        || !CollectionUtils.isEmpty(preference.getWorkModes())
                        || !CollectionUtils.isEmpty(preference.getJobLevels())
        ));
    }

    private record CompletionCriterion(String code, String label, boolean completed) {
    }
}
