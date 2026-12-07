package com.jubhub.model.dto.response;

import com.jubhub.model.enums.EmploymentStatus;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateEmploymentStatusResponse {
    private UUID id;

    private EmploymentStatus employmentStatus;

    private String employmentStatusName;

    private Instant updatedAt;
}
