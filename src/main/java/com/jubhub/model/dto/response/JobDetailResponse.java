package com.jubhub.model.dto.response;

public record JobDetailResponse(
        JobSummaryResponse job,
        String description,
        String requirements,
        String benefits,
        String address,
        Integer quantity,
        CompanyDetailResponse company,
        boolean applied,
        String applicationEmail,
        String applicationInstructions
) {
}
