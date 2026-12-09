package com.jubhub.model.dto.request;

import com.jubhub.model.enums.LanguageProficiencyLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateLanguageCreateRequest {

    @NotNull(message = "ID ngoại ngữ không được để trống")
    @Schema(description = "ID của ngoại ngữ trong danh mục languages", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID languageId;

    @NotNull(message = "Trình độ ngoại ngữ không được để trống")
    @Schema(
            description = "Trình độ: BEGINNER, ELEMENTARY, INTERMEDIATE, UPPER_INTERMEDIATE, ADVANCED, PROFICIENT, NATIVE",
            example = "INTERMEDIATE"
    )
    private LanguageProficiencyLevel proficiencyLevel;
}
