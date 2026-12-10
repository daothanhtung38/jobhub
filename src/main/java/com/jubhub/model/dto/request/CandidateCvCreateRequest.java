package com.jubhub.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record CandidateCvCreateRequest(
        @NotBlank(message = "Tiêu đề CV không được để trống")
        @Size(max = 255, message = "Tiêu đề CV tối đa 255 ký tự")
        String title,

        @Schema(description = "ID kỹ năng trong hồ sơ. Bỏ qua để lấy tất cả hoặc gửi [] để tạo CV chưa có kỹ năng.")
        Set<@NotNull UUID> skillIds,

        @Schema(description = "Vị trí ứng tuyển dành cho CV này", example = "Backend Developer", maxLength = 255)
        String targetPosition
) {
}
