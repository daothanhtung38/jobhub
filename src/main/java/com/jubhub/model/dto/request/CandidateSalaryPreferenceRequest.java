package com.jubhub.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateSalaryPreferenceRequest {
    @DecimalMin(
            value = "0",
            message = "Mức lương tối thiểu không được âm"
    )
    @Digits(
            integer = 13,
            fraction = 2,
            message = "Mức lương tối thiểu không hợp lệ"
    )
    private BigDecimal expectedSalaryMin;

    @DecimalMin(
            value = "0",
            message = "Mức lương tối đa không được âm"
    )
    @Digits(
            integer = 13,
            fraction = 2,
            message = "Mức lương tối đa không hợp lệ"
    )
    private BigDecimal expectedSalaryMax;

    @NotNull(
            message = "Vui lòng chọn hình thức mức lương mong muốn"
    )
    private Boolean salaryNegotiable;
}
