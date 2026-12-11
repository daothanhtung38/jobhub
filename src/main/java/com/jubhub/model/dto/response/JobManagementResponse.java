package com.jubhub.model.dto.response;

import com.jubhub.model.enums.JobStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class JobManagementResponse extends JobSummaryResponse {
    private JobStatus status;
    private String description;
    private String requirements;
    private String benefits;
    private String address;
    private Integer quantity;
    private String applicationEmail;
    private String applicationInstructions;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant submittedAt;
    private Instant reviewedAt;
    private UUID reviewedBy;
    private String reviewNote;
    private Long version;
}
