package com.jubhub.model.dto.response;

import java.util.UUID;

public record CompanyDetailResponse(
        UUID id,
        String name,
        String logoUrl,
        String description,
        String website,
        String address,
        String coverUrl,
        UUID industryId,
        String industryName
) {
}
