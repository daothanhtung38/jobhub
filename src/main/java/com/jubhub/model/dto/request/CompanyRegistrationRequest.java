package com.jubhub.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record CompanyRegistrationRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 32) @Pattern(regexp = "[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*") String taxCode,
        @NotBlank @Email @Size(max = 255) String contactEmail,
        @NotBlank @Size(max = 500) String address,
        @NotBlank @Size(max = 10000) String description,
        @Size(max = 500) @Pattern(regexp = "(?i)(?:https?://\\S+)?") String website,
        @NotNull MultipartFile document
) {
}
