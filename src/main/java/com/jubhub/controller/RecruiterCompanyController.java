package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CompanyRegistrationRequest;
import com.jubhub.model.dto.response.CompanyDetailResponse;
import com.jubhub.model.dto.response.CompanyMembershipResponse;
import com.jubhub.model.dto.response.CompanyReviewResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.CompanyReviewService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recruiters")
@RequiredArgsConstructor
@Tag(name = "Doanh nghiệp của nhà tuyển dụng")
public class RecruiterCompanyController {
    private final CompanyReviewService service;

    @GetMapping("/companies")
    public ApiResponse<PageResponse<CompanyDetailResponse>> directory(
            @RequestParam(defaultValue = "") @Size(max = 255) String keyword,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy danh sách doanh nghiệp đã xác minh", service.directory(keyword, page, size));
    }

    @PostMapping(value = "/companies", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CompanyReviewResponse> register(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @ModelAttribute CompanyRegistrationRequest request) {
        return submitted(service.register(principal.getUser(), request));
    }

    @PostMapping(value = "/companies/{companyId}/join-requests", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CompanyReviewResponse> join(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId,
            @RequestParam(required = false) @Size(max = 2000) String note,
            @RequestPart("document") MultipartFile document) {
        return submitted(service.join(principal.getUser(), companyId, note, document));
    }

    @GetMapping("/companies/mine")
    public ApiResponse<List<CompanyMembershipResponse>> memberships(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal) {
        return ApiResponse.success("Lấy quyền theo doanh nghiệp", service.memberships(principal.getUser().getId()));
    }

    @GetMapping("/company-requests")
    public ApiResponse<PageResponse<CompanyReviewResponse>> requests(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy yêu cầu doanh nghiệp của bạn",
                service.myRequests(principal.getUser().getId(), page, size));
    }

    @GetMapping("/company-requests/{requestId}/document")
    public ResponseEntity<Resource> download(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID requestId) {
        return service.ownDocument(principal.getUser().getId(), requestId).toHttpResponse();
    }

    private ApiResponse<CompanyReviewResponse> submitted(CompanyReviewResponse response) {
        return ApiResponse.<CompanyReviewResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Đã gửi hồ sơ cho quản trị viên xét duyệt")
                .data(response)
                .build();
    }
}
