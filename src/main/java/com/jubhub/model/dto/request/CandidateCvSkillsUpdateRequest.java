package com.jubhub.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record CandidateCvSkillsUpdateRequest(
        @NotNull(message = "Danh sách kỹ năng không được để trống")
        @Schema(description = "Toàn bộ ID kỹ năng muốn hiển thị trên CV. Gửi [] để xóa các kỹ năng khỏi CV.")
        Set<@NotNull UUID> skillIds
) {
}
