package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyHeadquartersRequest(@NotBlank @Size(max = 500) String address) {
}
