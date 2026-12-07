package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateSearchabilityRequest {
    @NotNull(
            message = "Trạng thái cho phép tìm kiếm không được để trống"
    )
    private Boolean isSearchable;
}
