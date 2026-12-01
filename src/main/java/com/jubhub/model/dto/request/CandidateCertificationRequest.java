package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CandidateCertificationRequest {
    @NotBlank(message = "Tên chứng chỉ không được để trống")
    @Size(
            max = 255,
            message = "Tên chứng chỉ không được vượt quá 255 ký tự"
    )
    private String name;

    @NotBlank(message = "Tổ chức cấp chứng chỉ không được để trống")
    @Size(
            max = 255,
            message = "Tên tổ chức không được vượt quá 255 ký tự"
    )
    private String issuer;

    @NotNull(message = "Ngày cấp chứng chỉ không được để trống")
    @PastOrPresent(message = "Ngày cấp chứng chỉ không được ở tương lai")
    private LocalDate issuedAt;

    private LocalDate expiresAt;

    @URL(message = "Đường dẫn chứng chỉ không hợp lệ")
    @Size(
            max = 500,
            message = "Đường dẫn chứng chỉ không được vượt quá 500 ký tự"
    )
    private String credentialUrl;
}
