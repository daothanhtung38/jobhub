package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.JobApplicationStatusRequest;
import com.jubhub.model.dto.response.JobApplicationDetailResponse;
import com.jubhub.model.dto.response.JobApplicationSummaryResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.JobApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Tag(name = "Quản lý hồ sơ ứng tuyển")
@RequestMapping("/api/recruiters/job-applications")
@RequiredArgsConstructor
public class RecruiterJobApplicationController {
    private final JobApplicationService service;

    @GetMapping
    public ApiResponse<PageResponse<JobApplicationSummaryResponse>> inbox(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy danh sách hồ sơ đã nhận thành công",
                service.recruiterInbox(principal.getUser().getId(), page, size));
    }

    @GetMapping("/{applicationId}")
    public ApiResponse<JobApplicationDetailResponse> detail(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID applicationId) {
        return ApiResponse.success("Lấy hồ sơ ứng tuyển thành công",
                service.recruiterDetail(principal.getUser().getId(), applicationId));
    }

    @GetMapping("/{applicationId}/cv/download")
    public ResponseEntity<Resource> downloadPdf(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID applicationId) {
        return service.recruiterPdf(principal.getUser().getId(), applicationId).toHttpResponse();
    }

    @Operation(summary = "Cập nhật giai đoạn tuyển dụng",
            description = "Chuyển hồ sơ sang giai đoạn kế tiếp hoặc REJECTED khi hồ sơ còn đang xử lý.")
    @PutMapping("/{applicationId}/status")
    public ApiResponse<JobApplicationSummaryResponse> updateStatus(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID applicationId,
            @Valid @RequestBody JobApplicationStatusRequest request) {
        return ApiResponse.success("Cập nhật trạng thái ứng tuyển thành công",
                service.updateStatus(principal.getUser().getId(), applicationId, request.status()));
    }
}
