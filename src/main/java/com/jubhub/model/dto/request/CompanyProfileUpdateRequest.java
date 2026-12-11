package com.jubhub.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CompanyProfileUpdateRequest(
        @Size(max = 500) @Pattern(regexp = HTTP_URL, message = "Logo phải là URL HTTP hoặc HTTPS") String logoUrl,
        @Size(max = 500) @Pattern(regexp = HTTP_URL, message = "Ảnh bìa phải là URL HTTP hoặc HTTPS") String coverUrl,
        @Size(max = 10000) String description,
        UUID industryId,
        @Size(max = 500) @Pattern(regexp = HTTP_URL, message = "Website phải là URL HTTP hoặc HTTPS") String website,
        @Email @Size(max = 255) String contactEmail
) {
    private static final String HTTP_URL = "(?i)(?:https?://[^/\\s][^\\s]*)?";
}
