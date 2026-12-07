package com.jubhub.model.dto.response;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateSearchabilityResponse {
    private UUID id;

    private Boolean isSearchable;

    private Instant updatedAt;
}
