package com.jubhub.model.dto.request;

import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.WorkMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RecruiterJobCreateRequest(
        @NotNull UUID industryId,
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 20000) String description,
        @Size(max = 20000) String requirements,
        @Size(max = 20000) String benefits,
        @Size(max = 20) String provinceCode,
        @Size(max = 500) String address,
        @PositiveOrZero @Digits(integer = 13, fraction = 2) BigDecimal salaryMin,
        @PositiveOrZero @Digits(integer = 13, fraction = 2) BigDecimal salaryMax,
        Boolean salaryNegotiable,
        @PositiveOrZero @Digits(integer = 3, fraction = 1) BigDecimal requiredExperienceYears,
        @NotNull EmploymentType employmentType,
        @NotNull WorkMode workMode,
        @NotNull JobLevel jobLevel,
        @Positive Integer quantity,
        @NotNull @Future Instant deadline,
        @Email @Size(max = 255) String applicationEmail,
        @Size(max = 4000) String applicationInstructions
) {
    @AssertTrue(message = "Lương tối đa phải lớn hơn hoặc bằng lương tối thiểu")
    @Schema(hidden = true)
    public boolean isSalaryRangeValid() {
        return salaryMin == null || salaryMax == null || salaryMin.compareTo(salaryMax) <= 0;
    }
}
