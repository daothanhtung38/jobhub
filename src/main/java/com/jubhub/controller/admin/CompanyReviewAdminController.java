package com.jubhub.controller.admin;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CompanyReviewDecision;
import com.jubhub.model.dto.response.CompanyReviewResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.enums.CompanyReviewStatus;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.CompanyReviewService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/company-requests")
@RequiredArgsConstructor
@Tag(name = "Xét duyệt doanh nghiệp")
public class CompanyReviewAdminController {
    private final CompanyReviewService service;

    @GetMapping
    public ApiResponse<PageResponse<CompanyReviewResponse>> list(
            @RequestParam(defaultValue = "PENDING") CompanyReviewStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy hồ sơ doanh nghiệp", service.adminRequests(status, page, size));
    }

    @GetMapping("/{requestId}/document")
    public ResponseEntity<Resource> document(@PathVariable UUID requestId) {
        return service.document(requestId).toHttpResponse();
    }

    @PutMapping("/{requestId}/decision")
    public ApiResponse<CompanyReviewResponse> decide(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID requestId, @Valid @RequestBody CompanyReviewDecision decision) {
        return ApiResponse.success("Đã xét duyệt hồ sơ",
                service.review(principal.getUser().getId(), requestId, decision));
    }
}
