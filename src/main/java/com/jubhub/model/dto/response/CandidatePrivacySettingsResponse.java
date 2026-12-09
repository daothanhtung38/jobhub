package com.jubhub.model.dto.response;

import com.jubhub.model.enums.EmploymentStatus;
import com.jubhub.model.enums.ProfileVisibility;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidatePrivacySettingsResponse {
    private EmploymentStatus employmentStatus;

    private String employmentStatusName;

    private Boolean isSearchable;

    private ProfileVisibility profileVisibility;

    private String profileVisibilityName;
}
