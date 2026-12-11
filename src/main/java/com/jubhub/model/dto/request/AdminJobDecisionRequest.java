package com.jubhub.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AdminJobDecisionRequest(
        @NotNull @Schema(description = "Phiên bản tin đã xem trong danh sách hoặc chi tiết") @PositiveOrZero Long version,
        @NotNull Boolean approved,
        @Size(max = 2000) String reviewNote
) {
}
