package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record JobApplicationCreateRequest(
        @NotNull(message = "Vui lòng chọn việc làm") UUID jobId,
        @NotNull(message = "Vui lòng chọn CV") UUID cvId,
        @Size(max = 4000, message = "Thư giới thiệu tối đa 4000 ký tự") String coverLetter
) {
}
