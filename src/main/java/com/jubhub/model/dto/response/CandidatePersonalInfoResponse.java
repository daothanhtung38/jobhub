package com.jubhub.model.dto.response;


import com.jubhub.model.enums.Gender;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidatePersonalInfoResponse {
    private UUID id;

    private UUID userId;

    private String fullName;

    private String email;

    private String phone;

    private String avatarUrl;

    private String headline;

    private LocalDate dateOfBirth;

    private Gender gender;

    private String address;

    private String provinceCode;

    private String summary;

    private BigDecimal yearsOfExperience;
}
