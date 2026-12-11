package com.jubhub.model.dto.response;

import com.jubhub.model.enums.JobApplicationStatus;

import java.time.Instant;
import java.util.UUID;

public record JobApplicationNotificationResponse(
        UUID id, UUID applicationId, JobApplicationStatus status, String message, Instant createdAt, Instant readAt
) {
}
