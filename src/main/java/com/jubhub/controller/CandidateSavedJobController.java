package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.JobSearchRequest;
import com.jubhub.model.dto.response.JobSummaryResponse;
import com.jubhub.model.dto.response.PageResponse;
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
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Saved Jobs", description = "Quản lý việc làm đã lưu của ứng viên")
@RestController
@RequestMapping("/api/candidates/saved-jobs")
@RequiredArgsConstructor
public class CandidateSavedJobController {
    private final IJobService jobService;

    @Operation(summary = "Liệt kê việc làm đã lưu còn hoạt động")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<JobSummaryResponse>>> getSavedJobs(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute @ParameterObject JobSearchRequest request) {
        var jobs = jobService.getSavedJobs(userDetails.getUser(), request);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Lấy danh sách việc làm đã lưu thành công", jobs));
    }

    @Operation(summary = "Lưu việc làm")
    @PutMapping("/{jobId}")
    public ResponseEntity<Void> saveJob(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("jobId") UUID jobId) {
        jobService.saveJob(userDetails.getUser(), jobId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Bỏ lưu việc làm")
    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> unsaveJob(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("jobId") UUID jobId) {
        jobService.unsaveJob(userDetails.getUser(), jobId);
        return ResponseEntity.noContent().build();
    }
}
