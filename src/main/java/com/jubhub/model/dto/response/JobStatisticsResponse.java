package com.jubhub.model.dto.response;

import java.util.UUID;

public record JobStatisticsResponse(UUID jobId, long viewCount, long applicationCount) {
}
