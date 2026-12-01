package com.jubhub.model.dto.response;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CandidateProjectResponse {
    private UUID id;

    private String projectName;

    private String role;

    private String description;

    private String technologies;

    private Integer teamSize;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isCurrent;

    private String githubUrl;

    private String demoUrl;

    private Instant createdAt;

    private Instant updatedAt;
}
