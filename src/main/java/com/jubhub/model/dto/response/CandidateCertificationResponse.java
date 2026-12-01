package com.jubhub.model.dto.response;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateCertificationResponse {
    private UUID id;

    private String name;

    private String issuer;

    private LocalDate issuedAt;

    private LocalDate expiresAt;

    private String credentialUrl;

    private Instant createdAt;

    private Instant updatedAt;
}
