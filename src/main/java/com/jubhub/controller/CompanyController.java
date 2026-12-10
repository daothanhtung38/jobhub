package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.response.CompanyDetailResponse;
import com.jubhub.service.interfaces.IJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
