package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CandidateCvCreateRequest;
import com.jubhub.model.dto.request.CandidateCvSkillsUpdateRequest;
import com.jubhub.model.dto.response.CandidateCvResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.CandidateCvService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Candidate CV", description = "Quản lý kỹ năng trong CV online")
@RestController
@RequestMapping("/api/candidates/cvs")
@RequiredArgsConstructor
public class CandidateCvController {
    private final CandidateCvService candidateCvService;

    @Operation(summary = "Tạo CV online với kỹ năng từ hồ sơ")
    @PostMapping
    public ResponseEntity<ApiResponse<CandidateCvResponse>> createOnlineCv(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateCvCreateRequest request) {
        CandidateCvResponse response = candidateCvService.createOnlineCv(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Tạo CV online thành công", response));
    }

    @Operation(summary = "Xem chi tiết CV online")
    @GetMapping("/{cvId}")
    public ResponseEntity<ApiResponse<CandidateCvResponse>> getOnlineCv(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("cvId") UUID cvId) {
        CandidateCvResponse response = candidateCvService.getOnlineCv(userDetails.getUser(), cvId);
        return ResponseEntity.ok(ApiResponse.success("Lấy CV online thành công", response));
    }

    @Operation(summary = "Cập nhật danh sách kỹ năng trên CV online")
    @PutMapping("/{cvId}/skills")
    public ResponseEntity<ApiResponse<CandidateCvResponse>> updateCvSkills(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("cvId") UUID cvId,
            @Valid @RequestBody CandidateCvSkillsUpdateRequest request) {
        CandidateCvResponse response = candidateCvService.updateCvSkills(userDetails.getUser(), cvId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật kỹ năng trên CV thành công", response));
    }
}
