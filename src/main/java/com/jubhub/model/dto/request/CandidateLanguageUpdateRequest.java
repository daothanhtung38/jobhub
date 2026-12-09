package com.jubhub.model.dto.request;

import com.jubhub.model.enums.LanguageProficiencyLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateLanguageUpdateRequest {

    @NotNull(message = "Trình độ ngoại ngữ không được để trống")
    @Schema(
            description = "Trình độ: BEGINNER, ELEMENTARY, INTERMEDIATE, UPPER_INTERMEDIATE, ADVANCED, PROFICIENT, NATIVE",
            example = "ADVANCED"
    )
    private LanguageProficiencyLevel proficiencyLevel;
}
