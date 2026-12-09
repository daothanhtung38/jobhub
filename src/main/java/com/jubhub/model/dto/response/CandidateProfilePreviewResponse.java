package com.jubhub.model.dto.response;

import com.jubhub.model.enums.EmploymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Builder
public record CandidateProfilePreviewResponse(
        UUID id,
        String fullName,
        String avatarUrl,
        String headline,
        String summary,
        String provinceCode,
        BigDecimal yearsOfExperience,
        EmploymentStatus employmentStatus,
        List<CandidateEducationResponse> educations,
        List<CandidateExperiencesResponse> experiences,
        List<CandidateSkillResponse> skills,
        List<CandidateProjectResponse> projects,
        List<CandidateCertificationResponse> certifications,
        List<CandidateLanguageResponse> languages,
        CandidateJobPreferenceResponse jobPreference
) {
}
