package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.CandidateCvCreateRequest;
import com.jubhub.model.dto.request.CandidateCvSkillsUpdateRequest;
import com.jubhub.model.dto.request.CandidateCvTargetPositionRequest;
import com.jubhub.model.dto.request.CandidateSearchabilityRequest;
import com.jubhub.model.dto.response.CandidateCvPrivacyResponse;
import com.jubhub.model.dto.response.CandidateCvResponse;
import com.jubhub.model.dto.response.CandidateCvSummaryResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.CandidateCvService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Tag(name = "Candidate CV", description = "Quản lý CV online và CV PDF của ứng viên")
@RestController
@RequestMapping("/api/candidates/cvs")
@RequiredArgsConstructor
@Slf4j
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

    @Operation(summary = "Liệt kê CV của ứng viên",
            description = "Có thể lọc theo tên vị trí ứng tuyển, không phân biệt hoa thường.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CandidateCvSummaryResponse>>> getCandidateCvs(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(value = "targetPosition", required = false) String targetPosition) {
        List<CandidateCvSummaryResponse> cvs = candidateCvService.getCandidateCvs(userDetails.getUser(), targetPosition);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách CV thành công", cvs));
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

    @Operation(summary = "Cập nhật vị trí ứng tuyển của CV")
    @PutMapping("/{cvId}/target-position")
    public ResponseEntity<ApiResponse<CandidateCvSummaryResponse>> updateTargetPosition(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("cvId") UUID cvId,
            @Valid @RequestBody CandidateCvTargetPositionRequest request) {
        CandidateCvSummaryResponse cv = candidateCvService.updateTargetPosition(
                userDetails.getUser(), cvId, request.targetPosition());
        return ResponseEntity.ok(ApiResponse.success("Cập nhật vị trí ứng tuyển của CV thành công", cv));
    }

    @Operation(summary = "Xem quyền riêng tư của CV")
    @GetMapping("/{cvId}/privacy")
    public ResponseEntity<ApiResponse<CandidateCvPrivacyResponse>> getPrivacy(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("cvId") UUID cvId) {
        CandidateCvPrivacyResponse response = candidateCvService.getPrivacy(userDetails.getUser(), cvId);
        return ResponseEntity.ok(ApiResponse.success("Lấy quyền riêng tư của CV thành công", response));
    }

    @Operation(summary = "Cập nhật quyền riêng tư của CV",
            description = "Nhà tuyển dụng chỉ thấy CV khi quyền tìm kiếm được bật cho cả CV và hồ sơ ứng viên.")
    @PutMapping("/{cvId}/privacy")
    public ResponseEntity<ApiResponse<CandidateCvPrivacyResponse>> updatePrivacy(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("cvId") UUID cvId,
            @Valid @RequestBody CandidateSearchabilityRequest request) {
        CandidateCvPrivacyResponse response = candidateCvService.updatePrivacy(
                userDetails.getUser(), cvId, request.getIsSearchable());
        return ResponseEntity.ok(ApiResponse.success("Cập nhật quyền riêng tư của CV thành công", response));
    }

    @Operation(summary = "Tải CV PDF lên hệ thống")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CandidateCvSummaryResponse>> uploadCv(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "targetPosition", required = false) String targetPosition
    ) {
        CandidateCvSummaryResponse cv;
        try {
            cv = candidateCvService.uploadPdf(userDetails.getUser(), file, title, targetPosition);
        } catch (DataAccessException | TransactionException ex) {
            log.error("Không thể lưu metadata CV PDF", ex);
            throw new DuplicateResourceException("Không thể lưu thông tin CV", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<CandidateCvSummaryResponse>builder()
                        .status(HttpStatus.CREATED.value())
                        .message("Tải CV lên thành công")
                        .data(cv)
                        .build());
    }

    @Operation(summary = "Tải xuống CV PDF của ứng viên")
    @GetMapping(value = "/{cvId}/download")
    public ResponseEntity<Resource> downloadCv(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("cvId") UUID cvId) {
        return candidateCvService.downloadPdf(userDetails.getUser(), cvId).toHttpResponse();
    }
}
