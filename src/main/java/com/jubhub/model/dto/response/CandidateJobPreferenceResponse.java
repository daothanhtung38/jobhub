package com.jubhub.model.dto.response;

import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateJobPreferenceResponse {
    private UUID id;

    private String preferredJobTitle;

    private BigDecimal expectedSalaryMin;

    private BigDecimal expectedSalaryMax;

    private String salaryCurrency;

    private Boolean salaryNegotiable;

    private Set<String> preferredLocations;

    private Set<EmploymentType> employmentTypes;

    private Set<WorkMode> workModes;

    private Set<JobLevel> jobLevels;

    private Instant createdAt;

    private Instant updatedAt;
}
