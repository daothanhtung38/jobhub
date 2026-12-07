package com.jubhub.model.dto.request;

import com.jubhub.model.enums.EmploymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CandidateEmploymentStatusRequest {
    @NotNull(
            message = "Trạng thái tìm việc không được để trống"
    )
    private EmploymentStatus employmentStatus;
}
