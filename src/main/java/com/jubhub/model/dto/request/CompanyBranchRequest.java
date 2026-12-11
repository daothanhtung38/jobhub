package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyBranchRequest(@NotBlank @Size(max = 255) String name,
                                   @NotBlank @Size(max = 500) String address,
                                   @Size(max = 20) String provinceCode) {
}
