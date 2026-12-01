package com.jubhub.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CandidateProjectRequest {
    @NotBlank(message = "Tên dự án không được để trống")
    @Size(
            max = 255,
            message = "Tên dự án không được vượt quá 255 ký tự"
    )
    private String projectName;

    @Size(
            max = 100,
            message = "Vai trò không được vượt quá 100 ký tự"
    )
    private String role;

    @Size(
            max = 5000,
            message = "Mô tả không được vượt quá 5000 ký tự"
    )
    private String description;

    @Size(
            max = 1000,
            message = "Công nghệ không được vượt quá 1000 ký tự"
    )
    private String technologies;

    @Min(
            value = 1,
            message = "Số thành viên phải lớn hơn hoặc bằng 1"
    )
    private Integer teamSize;

    @NotNull(message = "Ngày bắt đầu không được để trống")
    @PastOrPresent(message = "Ngày bắt đầu không được ở tương lai")
    private LocalDate startDate;

    @PastOrPresent(message = "Ngày kết thúc không được ở tương lai")
    private LocalDate endDate;

    @Builder.Default
    private Boolean isCurrent = false;

    @URL(message = "Đường dẫn GitHub không hợp lệ")
    @Size(max = 500)
    private String githubUrl;

    @URL(message = "Đường dẫn demo không hợp lệ")
    @Size(max = 500)
    private String demoUrl;
}
