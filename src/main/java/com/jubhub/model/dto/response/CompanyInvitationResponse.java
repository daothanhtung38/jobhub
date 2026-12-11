package com.jubhub.model.dto.response;

import com.jubhub.model.enums.CompanyInvitationStatus;

import java.time.Instant;
import java.util.UUID;

public record CompanyInvitationResponse(UUID id, UUID companyId, String companyName, String email,
                                        boolean canPublishJobs, CompanyInvitationStatus status,
                                        Instant expiresAt, Instant createdAt) {
}
