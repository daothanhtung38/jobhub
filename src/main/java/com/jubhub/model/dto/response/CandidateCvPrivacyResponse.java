package com.jubhub.model.dto.response;

import java.time.Instant;
import java.util.UUID;

public record CandidateCvPrivacyResponse(UUID id, boolean isSearchable, Instant updatedAt) {
}
