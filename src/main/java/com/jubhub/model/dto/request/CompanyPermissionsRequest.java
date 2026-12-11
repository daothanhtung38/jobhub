package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotNull;

public record CompanyPermissionsRequest(@NotNull Boolean canPublishJobs, @NotNull Boolean canManageCompany) {
}
