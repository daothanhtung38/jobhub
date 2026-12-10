package com.jubhub.model.dto.response;

import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSummaryResponse {
    private UUID id;
    private String title;

    private UUID companyId;
    private String companyName;
    private String companyLogo;

    private UUID industryId;
    private String industryName;
    private String provinceCode;

    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private Boolean salaryNegotiable;
    private BigDecimal requiredExperienceYears;

    private EmploymentType employmentType;
    private WorkMode workMode;
    private JobLevel jobLevel;
    private Instant publishedAt;
    private Instant deadline;
    private Boolean saved;
}
