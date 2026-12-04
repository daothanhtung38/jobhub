package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.*;
import com.jubhub.model.dto.response.CandidateJobPreferenceResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.CandidateJobPreferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Job Preference", description = "Quản lý tiêu chí công việc mong muốn của ứng viên")
@RestController
@RequestMapping("/api/candidates/jobpreference")
@RequiredArgsConstructor
public class CandidateJobPreferenceController {
    private final CandidateJobPreferenceService candidateJobPreferenceService;

    @Operation(summary = "Lấy tiêu chí công việc mong muốn", description = "Lấy toàn bộ tiêu chí mong muốn của ứng viên đang đăng nhập")
    @GetMapping
    public ResponseEntity<ApiResponse<CandidateJobPreferenceResponse>> getJobPreference(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.getJobPreference(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("Lấy tiêu chí công việc mong muốn thành công", response));
    }

    @Operation(summary = "Cập nhật vị trí mong muốn", description = "Cập nhật vị trí mong muốn của ứng viên đang đăng nhập")
    @PutMapping("/job")
    public ResponseEntity<ApiResponse<CandidateJobPreferenceResponse>> updateJobPreference(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateJobPreferenceRequest request
    ) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.updateJobPreference(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật vị trí mong muốn thành công", response));
    }

    @Operation(summary = "Cập nhật địa điểm làm việc mong muốn", description = "Cập nhật danh sách địa điểm làm việc mong muốn của ứng viên")
    @PutMapping("/location")
    public ResponseEntity<ApiResponse<CandidateJobPreferenceResponse>> updateLocationPreference(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateLocationPreferenceRequest request
    ) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.updateLocationPreference(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật địa điểm làm việc mong muốn thành công", response));
    }

    @Operation(summary = "Cập nhật mức lương mong muốn", description = "Cập nhật mức lương mong muốn của ứng viên")
    @PutMapping("/salary")
    public ResponseEntity<ApiResponse<CandidateJobPreferenceResponse>> updateSalary(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateSalaryPreferenceRequest request
    ) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.updateSalary(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật mức lương mong muốn thành công", response));
    }

    @Operation(summary = "Cập nhật hình thức làm việc mong muốn")
    @PutMapping("/workTypes")
    public ResponseEntity<ApiResponse<CandidateJobPreferenceResponse>> updateWorkTypes(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateWorkTypePreferenceRequest request
    ) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.updateWorkType(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật hình thức làm việcmong muốn thành công", response));
    }

    @Operation(summary = "Cập nhật cấp bậc mong muốn")
    @PutMapping("/job-levels")
    public ResponseEntity<ApiResponse<CandidateJobPreferenceResponse>> updateJobLevels(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateJobLevelPreferenceRequest request
    ) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.updateJobLevels(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật cấp bậc mong muốn thành công", response));
    }
}
