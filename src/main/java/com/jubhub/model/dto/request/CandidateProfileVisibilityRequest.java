package com.jubhub.model.dto.request;

import com.jubhub.model.enums.ProfileVisibility;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateProfileVisibilityRequest {
    @NotNull(
            message = "Quyền hiển thị hồ sơ không được để trống"
    )
    private ProfileVisibility profileVisibility;
}
