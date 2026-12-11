package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.response.CompanyDetailResponse;
import com.jubhub.model.dto.response.CompanyPageResponse;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.RoleType;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.IJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Companies", description = "Thông tin công khai của doanh nghiệp đã xác minh")
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {
    private final IJobService jobService;

    @Operation(summary = "Xem thông tin doanh nghiệp đã xác minh")
    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponse<CompanyDetailResponse>> getCompanyDetail(
            @PathVariable("companyId") UUID companyId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy thông tin doanh nghiệp thành công", jobService.getCompanyDetail(companyId)));
    }

    @Operation(summary = "Xem trang doanh nghiệp và các tin đang tuyển")
    @GetMapping("/{companyId}/page")
    public ResponseEntity<ApiResponse<CompanyPageResponse>> getCompanyPage(
            @PathVariable UUID companyId,
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        User candidate = principal != null && principal.isEnabled() && principal.getUser().hasRole(RoleType.ROLE_CANDIDATE)
                ? principal.getUser() : null;
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Lấy trang doanh nghiệp", jobService.getCompanyPage(companyId, candidate, page, size)));
    }
}
