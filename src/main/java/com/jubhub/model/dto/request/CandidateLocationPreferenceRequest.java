package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Set;
@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CandidateLocationPreferenceRequest {
    @NotNull(
            message = "Danh sách địa điểm không được null"
    )
    @Size(
            max = 20,
            message = "Chỉ được chọn tối đa 20 địa điểm"
    )
    private Set<
                @NotBlank(message = "Mã địa điểm không được để trống")
                @Size(max = 20, message = "Mã địa điểm không hợp lệ")
                        String
                > preferredLocations;
}
