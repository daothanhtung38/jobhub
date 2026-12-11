package com.jubhub.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CompanyReviewDecision(
        @NotNull Boolean approved,
        @Schema(description = "Cấp quyền đăng tin cho nhà tuyển dụng khi duyệt", example = "true")
        Boolean canPublishJobs,
        @Size(max = 2000) String reviewNote
) {
}
