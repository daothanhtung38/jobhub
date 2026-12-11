package com.jubhub.model.dto.request;

import com.jubhub.model.enums.JobApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record JobApplicationStatusRequest(
        @Schema(example = "REVIEWING")
        @NotNull(message = "Vui lòng chọn trạng thái ứng tuyển") JobApplicationStatus status
) {
}
