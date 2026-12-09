package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CandidateEmploymentStatusRequest;
import com.jubhub.model.dto.request.CandidateProfileVisibilityRequest;
import com.jubhub.model.dto.request.CandidateSearchabilityRequest;
import com.jubhub.model.dto.request.UpdateCandidateProfileRequest;
import com.jubhub.model.dto.response.*;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.CandidateProfileService;
import com.jubhub.service.interfaces.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Candidate Profile", description = "Quản lý thông tin hồ sơ ứng viên")
@RestController
@RequestMapping("/api/candidates/me")
@RequiredArgsConstructor
public class CandidateProfileController {
    private final CandidateService candidateService;
    private final CandidateProfileService candidateProfileService;
    @Operation(summary = "Xem hồ sơ của tôi", description = "Lấy toàn bộ thông tin hồ sơ của ứng viên đang đăng nhập")
    @GetMapping
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        CandidateProfileResponse response = candidateService.getMyProfile(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin thành công", response));
    }

    @Operation(summary = "Cập nhật hồ sơ cá nhân", description = "Cập nhật thông tin chung, kinh nghiệm, mức lương mong muốn")
    @PutMapping
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> updateCandidateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateCandidateProfileRequest request) {
        CandidateProfileResponse response = candidateService.updateMyProfile(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin thành công", response));
    }

    @Operation(
            summary = "Cập nhật trạng thái tìm việc"
    )
    @PutMapping("/employment-status")
    public ResponseEntity<ApiResponse<CandidateEmploymentStatusResponse>>
    updateEmploymentStatus(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateEmploymentStatusRequest request
    ) {

        CandidateEmploymentStatusResponse response =
                candidateProfileService.updateEmploymentStatus(
                        userDetails.getUser(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Cập nhật trạng thái tìm việc thành công",
                        response
                )
        );
    }

    @Operation(
            summary = "Bật/tắt cho phép nhà tuyển dụng tìm kiếm hồ sơ"
    )
    @PutMapping("/searchability")
    public ResponseEntity<ApiResponse<CandidateSearchabilityResponse>>
    updateSearchability(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateSearchabilityRequest request
    ) {

        CandidateSearchabilityResponse response =
                candidateProfileService.updateSearchability(
                        userDetails.getUser(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Cập nhật quyền tìm kiếm hồ sơ thành công",
                        response
                )
        );
    }

    @Operation(
            summary = "Thiết lập quyền hiển thị hồ sơ"
    )
    @PutMapping("/visibility")
    public ResponseEntity<ApiResponse<CandidateProfileVisibilityResponse>>
    updateVisibility(

            @AuthenticationPrincipal CustomUserDetails userDetails,

            @Valid @RequestBody CandidateProfileVisibilityRequest request
    ) {

        CandidateProfileVisibilityResponse response =
                candidateProfileService.updateVisibility(
                        userDetails.getUser(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Cập nhật quyền hiển thị hồ sơ thành công",
                        response
                )
        );
    }

    @Operation(
            summary = "Lấy toàn bộ hồ sơ ứng viên"
    )
    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<CandidateProfileOverviewResponse>>
    getProfileOverview(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        CandidateProfileOverviewResponse response =
                candidateProfileService.getProfileOverview(
                        userDetails.getUser()
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy hồ sơ ứng viên thành công",
                        response
                )
        );
    }

    @Operation(summary = "Kiểm tra thông tin còn thiếu trong hồ sơ")
    @GetMapping("/completion")
    public ResponseEntity<ApiResponse<CandidateProfileCompletionResponse>> getProfileCompletion(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        CandidateProfileCompletionResponse response = candidateProfileService.getProfileCompletion(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("Đã kiểm tra độ hoàn thiện hồ sơ", response));
    }

    @Operation(summary = "Xem trước hồ sơ ứng viên đã lưu")
    @GetMapping("/preview")
    public ResponseEntity<ApiResponse<CandidateProfilePreviewResponse>> getProfilePreview(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        CandidateProfilePreviewResponse response = candidateProfileService.getProfilePreview(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("Lấy bản xem trước hồ sơ thành công", response));
    }
}
