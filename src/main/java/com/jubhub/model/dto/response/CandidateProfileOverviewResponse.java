package com.jubhub.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateProfileOverviewResponse {
    private UUID id;

    @Schema(description = "Phần trăm hoàn thiện hồ sơ. Mỗi mục được 10%: họ tên, email, ảnh đại diện, "
            + "số điện thoại, tiêu đề, giới thiệu, địa điểm, kỹ năng, quá trình học tập hoặc làm việc, mong muốn công việc.",
            minimum = "0", maximum = "100", example = "70")
    private int completionPercentage;

    @Builder.Default
    private List<CandidateProfileCompletionResponse.MissingItem> missingItems = List.of();

    // Thông tin cá nhân
    private CandidatePersonalInfoResponse personalInfo;

    // Học vấn
    @Builder.Default
    private List<CandidateEducationResponse> educations =
            List.of();

    // Kinh nghiệm làm việc
    @Builder.Default
    private List<CandidateExperiencesResponse> experiences =
            List.of();

    // Kỹ năng
    @Builder.Default
    private List<CandidateSkillResponse> skills =
            List.of();

    // Dự án cá nhân
    @Builder.Default
    private List<CandidateProjectResponse> projects =
            List.of();

    // Chứng chỉ
    @Builder.Default
    private List<CandidateCertificationResponse> certifications =
            List.of();

    // Ngoại ngữ
    @Builder.Default
    private List<CandidateLanguageResponse> languages =
            List.of();

    // Mong muốn công việc
    private CandidateJobPreferenceResponse jobPreference;

    // Quyền riêng tư
    private CandidatePrivacySettingsResponse privacySettings;

    private Instant createdAt;

    private Instant updatedAt;
}
