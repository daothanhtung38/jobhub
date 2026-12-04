package com.jubhub.model.dto.request;

import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.WorkMode;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateWorkTypePreferenceRequest {
    @NotNull(
            message = "Danh sách loại hình công việc không được null"
    )
    private Set<
                @NotNull(message = "Loại hình công việc không hợp lệ")
                        EmploymentType
                > employmentTypes;

    @NotNull(
            message = "Danh sách mô hình làm việc không được null"
    )
    private Set<
            @NotNull(message = "Mô hình làm việc không hợp lệ")
                    WorkMode
            > workModes;
}
