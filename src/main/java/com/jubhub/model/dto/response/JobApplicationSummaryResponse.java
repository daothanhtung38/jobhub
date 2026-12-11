package com.jubhub.model.dto.response;

import com.jubhub.model.enums.CvType;
import com.jubhub.model.enums.JobApplicationStatus;

import java.time.Instant;
import java.util.UUID;

public record JobApplicationSummaryResponse(
        UUID id, UUID jobId, String jobTitle, UUID companyId, String companyName, String applicantName,
        UUID sourceCvId, String cvTitle, CvType cvType, JobApplicationStatus status, Instant createdAt, Instant updatedAt
) {
}
