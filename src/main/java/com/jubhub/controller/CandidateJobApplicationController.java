package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.JobApplicationCreateRequest;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@Tag(name = "Ứng tuyển việc làm")
@RequestMapping("/api/candidates/job-applications")
@RequiredArgsConstructor
public class CandidateJobApplicationController {
    private final JobApplicationService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ApiResponse<JobApplicationSummaryResponse>> apply(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody JobApplicationCreateRequest request) {
        JobApplicationSummaryResponse application = service.apply(principal.getUser().getId(), request);
        return ResponseEntity.created(URI.create("/api/candidates/job-applications/" + application.id()))
                .body(ApiResponse.<JobApplicationSummaryResponse>builder()
                        .status(HttpStatus.CREATED.value())
                        .message("Ứng tuyển thành công")
                        .data(application)
                        .build());
    }

    @GetMapping
    public ApiResponse<PageResponse<JobApplicationSummaryResponse>> history(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy lịch sử ứng tuyển thành công",
                service.applicantHistory(principal.getUser().getId(), page, size));
    }

    @GetMapping("/{applicationId}")
    public ApiResponse<JobApplicationDetailResponse> detail(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID applicationId) {
        return ApiResponse.success("Lấy hồ sơ ứng tuyển thành công",
                service.applicantDetail(principal.getUser().getId(), applicationId));
    }

    @Operation(summary = "Rút hồ sơ ứng tuyển")
    @PutMapping("/{applicationId}/withdraw")
    public ApiResponse<JobApplicationSummaryResponse> withdraw(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID applicationId) {
        return ApiResponse.success("Rút hồ sơ ứng tuyển thành công",
                service.withdraw(principal.getUser().getId(), applicationId));
    }

    @GetMapping("/{applicationId}/cv/download")
    public ResponseEntity<Resource> downloadPdf(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID applicationId) {
        return service.applicantPdf(principal.getUser().getId(), applicationId).toHttpResponse();
    }
}
