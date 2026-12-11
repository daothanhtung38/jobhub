package com.jubhub.controller.admin;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.AdminJobDecisionRequest;
import com.jubhub.model.dto.response.JobManagementResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.enums.JobStatus;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.RecruiterJobPublishingService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/jobs")
@RequiredArgsConstructor
@Tag(name = "Kiểm duyệt tin tuyển dụng")
public class JobReviewAdminController {
    private final RecruiterJobPublishingService service;

    @GetMapping
    public ApiResponse<PageResponse<JobManagementResponse>> queue(
            @RequestParam(defaultValue = "PENDING_APPROVAL") JobStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy danh sách tin tuyển dụng theo trạng thái",
                service.reviewQueue(status, page, size));
    }

    @GetMapping("/{jobId}")
    public ApiResponse<JobManagementResponse> detail(@PathVariable UUID jobId) {
        return ApiResponse.success("Lấy nội dung tin kiểm duyệt", service.reviewDetail(jobId));
    }

    @PutMapping("/{jobId}/decision")
    public ApiResponse<JobManagementResponse> decide(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID jobId, @Valid @RequestBody AdminJobDecisionRequest request) {
        return ApiResponse.success("Đã kiểm duyệt tin tuyển dụng",
                service.decide(principal.getUser().getId(), jobId, request));
    }
}
