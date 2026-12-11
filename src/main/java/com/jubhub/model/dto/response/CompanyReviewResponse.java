package com.jubhub.model.dto.response;

import com.jubhub.model.enums.CompanyReviewStatus;
import com.jubhub.model.enums.CompanyReviewType;

import java.time.Instant;
import java.util.UUID;

public record CompanyReviewResponse(
        UUID id, UUID companyId, String companyName, String taxCode, String contactEmail, String address,
        String website, String description, UUID recruiterId, String recruiterName, CompanyReviewType type,
        CompanyReviewStatus status, String note, String documentFilename, String reviewNote,
        Instant reviewedAt, Instant createdAt
) {
}
