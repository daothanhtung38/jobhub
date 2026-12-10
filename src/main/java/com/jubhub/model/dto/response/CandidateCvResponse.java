package com.jubhub.model.dto.response;

import com.jubhub.model.enums.CvType;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record CandidateCvResponse(
        UUID id,
        String title,
        String targetPosition,
        CvType cvType,
        boolean isSearchable,
        JsonNode content,
        Instant createdAt,
        Instant updatedAt
) {
}
