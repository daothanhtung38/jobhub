package com.jubhub.model.dto.request;

import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.JobSortType;
import com.jubhub.model.enums.WorkMode;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSearchRequest {
    @Size(max = 200)
    private String keyword;

    @Size(max = 20)
    private String provinceCode;

    @Parameter(required = false, description = "Để trống để tìm ở mọi ngành. "
            + "Để lọc theo ngành, dùng industryId từ kết quả GET /api/jobs. "
            + "Ví dụ định dạng UUID: `550e8400-e29b-41d4-a716-446655440000`.")
    private UUID industryId;

    @DecimalMin("0")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal salaryMin;

    @DecimalMin("0")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal salaryMax;

    @DecimalMin("0")
    private BigDecimal experienceYears;

    private EmploymentType employmentType;
    private WorkMode workMode;
    private JobLevel jobLevel;

    @Builder.Default
    private JobSortType sortBy = JobSortType.NEWEST;

    @Min(0)
    @Builder.Default
    private Integer page = 0;

    @Min(1)
    @Max(100)
    @Builder.Default
    private Integer size = 10;

    @AssertTrue(message = "Khoảng lương không hợp lệ")
    public boolean isSalaryRangeValid() {
        return salaryMin == null || salaryMax == null || salaryMax.compareTo(salaryMin) >= 0;
    }
}
