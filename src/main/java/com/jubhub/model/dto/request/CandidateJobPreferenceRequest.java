package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateJobPreferenceRequest {
    @NotBlank(message = "Vị trí mong muốn không được để trống")
    @Size(
            max = 255,
            message = "Vị trí mong muốn không được vượt quá 255 ký tự"
    )
    private String preferredJobTitle;
}
