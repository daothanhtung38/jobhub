package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CandidateProjectRequest;
import com.jubhub.model.dto.response.CandidateProjectResponse;
import com.jubhub.model.entity.CandidateProject;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.CandidateProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Candidate Project", description = "Quản lý dự án của ứng viên")
@RestController
@RequestMapping("/api/candidates/projects")
@RequiredArgsConstructor
public class CandidateProjectController {
    private final CandidateProjectService candidateProjectService;

    @Operation(summary = "Thêm mới dự án", description = "Tạo một mục dự án mới cho ứng viên đăng nhập")
    @PostMapping
    public ResponseEntity<ApiResponse<CandidateProjectResponse>> createCandidateProject(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateProjectRequest request) {
        CandidateProjectResponse response = candidateProjectService.createCandidateProject(userDetails.getUser(), request);
        return ResponseEntity.ok(ApiResponse.success("Thêm mới dự án thành công", response));
    }

    @Operation(summary = "Lấy danh sách dự án", description = "Lấy danh sách dự án mới cho ứng viên đăng nhập")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CandidateProjectResponse>>> getAllCandidateProject(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<CandidateProjectResponse> response = candidateProjectService.getAllCandidateProject(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách dự án thành công", response));
    }

    @Operation(summary = "Lấy chi tiết dự án", description = "Lấy chi tiết dự án mới cho ứng viên đăng nhập")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CandidateProjectResponse>> getCandidateProjectById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("id") UUID id
            ) {
        CandidateProjectResponse response = candidateProjectService.getCandidateProjectById(userDetails.getUser(), id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết dự án thành công", response));
    }

    @Operation(summary = "Cập nhật dự án", description = "Cập nhât dự án mới cho ứng viên đăng nhập")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CandidateProjectResponse>> updateCandidateProject(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("id") UUID id,
            @Valid @RequestBody CandidateProjectRequest request
    ) {
        CandidateProjectResponse response = candidateProjectService.updateCandidateProject(userDetails.getUser(), request, id);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật dự án thành công", response));
    }

    @Operation(summary = "Xóa dự án", description = "Xóa dự án mới cho ứng viên đăng nhập")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCandidateProject(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("id") UUID id) {
        candidateProjectService.deleteCandidateProject(userDetails.getUser(), id);
        return ResponseEntity.ok(ApiResponse.success("Xóa dự án thành công", null));
    }

}
