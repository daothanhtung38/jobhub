package com.jubhub.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CandidateCvTargetPositionRequest(
        @NotNull(message = "Vui lòng gửi trường vị trí ứng tuyển")
        @Schema(description = "Vị trí ứng tuyển mới. Gửi chuỗi trống để bỏ vị trí đã gắn.",
                example = "Backend Developer", maxLength = 255)
        String targetPosition
) {
}
