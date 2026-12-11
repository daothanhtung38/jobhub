package com.jubhub.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyInvitationRequest(@NotBlank @Email @Size(max = 255) String email, Boolean canPublishJobs) {
}
