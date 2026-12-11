package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.JobDeadlineRequest;
import com.jubhub.model.dto.request.JobLifecycleRequest;
import com.jubhub.model.dto.request.RecruiterJobCreateRequest;
import com.jubhub.model.dto.response.JobManagementResponse;
import com.jubhub.model.dto.response.JobStatisticsResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.entity.Industry;
import com.jubhub.model.enums.JobStatus;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.RecruiterJobPublishingService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recruiters")
@RequiredArgsConstructor
@Tag(name = "Quản lý tin tuyển dụng")
public class RecruiterJobPublishingController {
    private static final String COMPANY_JOBS = "/companies/{companyId}/jobs";
    private final RecruiterJobPublishingService service;

    @GetMapping("/jobs/industries")
    public ApiResponse<List<Industry>> industries() {
        return ApiResponse.success("Lấy danh sách ngành nghề", service.industries());
    }

    @PostMapping(COMPANY_JOBS)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<JobManagementResponse> createDraft(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @Valid @RequestBody RecruiterJobCreateRequest request) {
        return ApiResponse.<JobManagementResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Đã lưu tin tuyển dụng dưới dạng bản nháp")
                .data(service.createDraft(principal.getUser().getId(), companyId, request))
                .build();
    }

    @GetMapping(COMPANY_JOBS)
    public ApiResponse<PageResponse<JobManagementResponse>> list(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy danh sách tin tuyển dụng",
                service.companyJobs(principal.getUser().getId(), companyId, status, page, size));
    }

    @GetMapping(COMPANY_JOBS + "/{jobId}")
    public ApiResponse<JobManagementResponse> detail(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @PathVariable UUID jobId) {
        return ApiResponse.success("Lấy chi tiết tin tuyển dụng",
                service.companyJob(principal.getUser().getId(), companyId, jobId));
    }

    @PutMapping(COMPANY_JOBS + "/{jobId}")
    public ApiResponse<JobManagementResponse> update(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @PathVariable UUID jobId,
            @Valid @RequestBody RecruiterJobCreateRequest request) {
        return ApiResponse.success("Đã cập nhật và lưu tin dưới dạng bản nháp",
                service.update(principal.getUser().getId(), companyId, jobId, request));
    }

    @DeleteMapping(COMPANY_JOBS + "/{jobId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDraft(@Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
                            @PathVariable UUID companyId, @PathVariable UUID jobId) {
        service.deleteDraft(principal.getUser().getId(), companyId, jobId);
    }

    @PutMapping(COMPANY_JOBS + "/{jobId}/lifecycle")
    public ApiResponse<JobManagementResponse> lifecycle(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @PathVariable UUID jobId, @Valid @RequestBody JobLifecycleRequest request) {
        return ApiResponse.success("Đã cập nhật trạng thái tin tuyển dụng",
                service.lifecycle(principal.getUser().getId(), companyId, jobId, request.action()));
    }

    @PutMapping(COMPANY_JOBS + "/{jobId}/deadline")
    public ApiResponse<JobManagementResponse> extend(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @PathVariable UUID jobId, @Valid @RequestBody JobDeadlineRequest request) {
        return ApiResponse.success("Đã gia hạn tin tuyển dụng",
                service.extend(principal.getUser().getId(), companyId, jobId, request.deadline()));
    }

    @GetMapping(COMPANY_JOBS + "/{jobId}/stats")
    public ApiResponse<JobStatisticsResponse> statistics(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @PathVariable UUID jobId) {
        return ApiResponse.success("Lấy thống kê tin tuyển dụng",
                service.statistics(principal.getUser().getId(), companyId, jobId));
    }
}
