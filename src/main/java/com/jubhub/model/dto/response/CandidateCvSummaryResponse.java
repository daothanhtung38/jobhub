package com.jubhub.model.dto.response;

import com.jubhub.model.enums.CvType;

import java.time.Instant;
import java.util.UUID;

public record CandidateCvSummaryResponse(
        UUID id,
        String title,
        String targetPosition,
        CvType cvType,
        String originalFileName,
        String mimeType,
        Long fileSize,
        Boolean isDefault,
        Boolean isSearchable,
        Instant createdAt,
        Instant updatedAt
) {
}
