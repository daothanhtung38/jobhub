package com.jubhub.model.dto.response;

import com.jubhub.model.enums.JobApplicationStatus;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record JobApplicationDetailResponse(
        JobApplicationSummaryResponse application,
        String coverLetter,
        String cvTargetPosition,
        UUID cvTemplateId,
        String cvFileName,
        JsonNode cvContent,
        List<StatusEvent> history
) {
    public record StatusEvent(JobApplicationStatus status, Instant createdAt) {
    }
}
