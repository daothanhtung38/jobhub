package com.jubhub.model.dto.request;

import com.jubhub.model.enums.JobLevel;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateJobLevelPreferenceRequest {
    @NotNull(
            message = "Danh sách cấp bậc không được null"
    )
    private Set<
                @NotNull(message = "Cấp bậc không hợp lệ")
                        JobLevel
                > jobLevels;
}
