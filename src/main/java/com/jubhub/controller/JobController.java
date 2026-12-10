package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.JobSearchRequest;
import com.jubhub.model.dto.response.JobDetailResponse;
import com.jubhub.model.dto.response.JobSummaryResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.RoleType;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.IJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Jobs", description = "Tìm kiếm việc làm")
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {
    private final IJobService jobService;

    @Operation(summary = "Tìm kiếm việc làm đang tuyển dụng")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<JobSummaryResponse>>> searchJobs(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute @ParameterObject JobSearchRequest request) {
        PageResponse<JobSummaryResponse> response = jobService.searchJobs(currentCandidate(userDetails), request);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Lấy danh sách việc làm thành công", response));
    }

    @Operation(summary = "Xem chi tiết việc làm đang tuyển dụng")
    @GetMapping("/{jobId}")
    public ResponseEntity<ApiResponse<JobDetailResponse>> getJobDetail(
            @PathVariable("jobId") UUID jobId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        JobDetailResponse response = jobService.getJobDetail(currentCandidate(userDetails), jobId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Lấy chi tiết việc làm thành công", response));
    }

    private User currentCandidate(CustomUserDetails details) {
        if (details == null || !details.isEnabled() || details.getAuthorities().stream().noneMatch(
                authority -> RoleType.ROLE_CANDIDATE.name().equals(authority.getAuthority()))) {
            return null;
        }
        return details.getUser();
    }
}
