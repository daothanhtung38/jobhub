package com.jubhub.model.dto.response;

import com.jubhub.model.enums.ProfileVisibility;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateProfileVisibilityResponse {
    private UUID id;

    private ProfileVisibility profileVisibility;

    private String profileVisibilityName;

    private Instant updatedAt;
}
