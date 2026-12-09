package com.jubhub.model.dto.response;

import com.jubhub.model.enums.LanguageProficiencyLevel;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateLanguageResponse {
    private UUID languageId;

    private String name;

    private String code;

    private LanguageProficiencyLevel proficiencyLevel;

    private String proficiencyLevelName;

    private Instant createdAt;

    private Instant updatedAt;
}
