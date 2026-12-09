package com.jubhub.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record CandidateProfileCompletionResponse(
        @Schema(description = "Phần trăm hoàn thiện hồ sơ", minimum = "0", maximum = "100", example = "90")
        int completionPercentage,
        List<MissingItem> missingItems
) {
    public record MissingItem(
            @Schema(description = "Mã mục còn thiếu", example = "skills")
            String code,
            @Schema(description = "Tên mục hiển thị", example = "Kỹ năng")
            String label
    ) {
    }
}
