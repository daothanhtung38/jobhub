package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CandidateCertificationRequest;
import com.jubhub.model.dto.response.CandidateCertificationResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.CandidateCertificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Certification", description = "Quản lý chứng chỉ ưng viên")
@RestController
@RequestMapping("/api/candidates/certifications")
@RequiredArgsConstructor

public class CandidateCertificationController {
    private final CandidateCertificationService candidateCertificationService;

    @Operation(summary = "Thêm mới chứng chỉ ứng viên", description = "Tạo một mục chứng chỉ mới cho ứng viên đang đăng nhập")
    @PostMapping
    public ResponseEntity<ApiResponse<CandidateCertificationResponse>> createCertification(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateCertificationRequest request) {
        CandidateCertificationResponse response = candidateCertificationService.createCandidateCertification(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Thêm mới chứng chỉ thành công", response));
    }


    @Operation(summary = "Lây danh sách chứng chỉ ứng viên", description = "Lấy danh sách chứng chỉ mới cho ứng viên đang đăng nhập")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CandidateCertificationResponse>>> getCandidateCertification(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<CandidateCertificationResponse> response = candidateCertificationService.getMyCandidateCertification(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chứng chỉ thành công", response));
    }

    @Operation(summary = "Lấy chi tiết chứng chỉ ứng viên", description = "Lấy chi tiết chứng chỉ mới cho ứng viên đang đăng nhập")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CandidateCertificationResponse>> getCandidateCertificationById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("id") UUID id) {
        CandidateCertificationResponse response = candidateCertificationService.getCertificationById(userDetails.getUser(), id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết chứng chỉ thành công", response));
    }

    @Operation(summary = "Cập nhật chứng chỉ ứng viên", description = "Cập nhật chứng chỉ mới cho ứng viên đang đăng nhập")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CandidateCertificationResponse>> updateCandidateCertification(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("id") UUID id,
            @Valid @RequestBody CandidateCertificationRequest request) {
        CandidateCertificationResponse response = candidateCertificationService.updateCertification(userDetails.getUser(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật chứng chỉ thành công", response));
    }

    @Operation(summary = "Xóa chứng chỉ ứng viên", description = "Xóa chứng chỉ mới cho ứng viên đang đăng nhập")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCandidateCertification(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("id") UUID id) {
        candidateCertificationService.deleteCertification(userDetails.getUser(), id);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật chứng chỉ thành công", null));
    }
}
