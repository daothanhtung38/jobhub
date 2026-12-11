package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CompanyBranchRequest;
import com.jubhub.model.dto.request.CompanyHeadquartersRequest;
import com.jubhub.model.dto.request.CompanyProfileUpdateRequest;
import com.jubhub.model.dto.response.CompanyBranchResponse;
import com.jubhub.model.dto.response.CompanyManagementResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.CompanyProfileService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/recruiters/companies/{companyId}")
@RequiredArgsConstructor
@Tag(name = "Hồ sơ và địa điểm doanh nghiệp")
public class RecruiterCompanyProfileController {
    private final CompanyProfileService service;

    @GetMapping("/profile")
    public ApiResponse<CompanyManagementResponse> profile(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId) {
        return ApiResponse.success("Lấy hồ sơ doanh nghiệp", service.profile(companyId, principal.getUser().getId()));
    }

    @PutMapping("/profile")
    public ApiResponse<CompanyManagementResponse> updateProfile(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @Valid @RequestBody CompanyProfileUpdateRequest request) {
        return ApiResponse.success("Đã cập nhật hồ sơ doanh nghiệp",
                service.updateProfile(companyId, principal.getUser().getId(), request));
    }

    @PutMapping("/headquarters")
    public ApiResponse<CompanyManagementResponse> updateHeadquarters(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @Valid @RequestBody CompanyHeadquartersRequest request) {
        return ApiResponse.success("Đã cập nhật trụ sở",
                service.updateHeadquarters(companyId, principal.getUser().getId(), request));
    }

    @PostMapping("/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CompanyBranchResponse> addBranch(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @Valid @RequestBody CompanyBranchRequest request) {
        return ApiResponse.<CompanyBranchResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Đã thêm chi nhánh")
                .data(service.addBranch(companyId, principal.getUser().getId(), request))
                .build();
    }

    @PutMapping("/branches/{branchId}")
    public ApiResponse<CompanyBranchResponse> updateBranch(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @PathVariable UUID branchId, @Valid @RequestBody CompanyBranchRequest request) {
        return ApiResponse.success("Đã cập nhật chi nhánh",
                service.updateBranch(companyId, principal.getUser().getId(), branchId, request));
    }

    @DeleteMapping("/branches/{branchId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBranch(@Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
                             @PathVariable UUID companyId, @PathVariable UUID branchId) {
        service.removeBranch(companyId, principal.getUser().getId(), branchId);
    }
}
