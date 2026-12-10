package com.jubhub.model.dto.response;

import com.jubhub.model.enums.CvType;

import java.util.UUID;

public record RecruiterCvSummaryResponse(UUID id, String title, String targetPosition, CvType cvType) {
}
