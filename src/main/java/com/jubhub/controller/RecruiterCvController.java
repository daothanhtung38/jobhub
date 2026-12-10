package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.response.CandidateCvResponse;
import com.jubhub.model.dto.response.RecruiterCvSummaryResponse;
import com.jubhub.service.interfaces.CandidateCvService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Recruiter CV", description = "CV được ứng viên cho phép nhà tuyển dụng tìm thấy")
@RestController
@RequestMapping("/api/recruiters/cvs")
@RequiredArgsConstructor
public class RecruiterCvController {
    private final CandidateCvService candidateCvService;

    @Operation(summary = "Liệt kê CV được chia sẻ với nhà tuyển dụng")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<RecruiterCvSummaryResponse>>> getVisibleCvs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Lấy danh sách CV thành công", candidateCvService.getRecruiterVisibleCvs(page, size)));
    }

    @Operation(summary = "Xem CV online được ứng viên chia sẻ")
    @GetMapping("/{cvId}")
    public ResponseEntity<ApiResponse<CandidateCvResponse>> getVisibleOnlineCv(@PathVariable UUID cvId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Lấy CV online thành công", candidateCvService.getRecruiterVisibleOnlineCv(cvId)));
    }

    @Operation(summary = "Tải CV PDF được ứng viên chia sẻ")
    @GetMapping("/{cvId}/download")
    public ResponseEntity<Resource> downloadVisiblePdf(@PathVariable UUID cvId) {
        return candidateCvService.downloadRecruiterVisiblePdf(cvId).toHttpResponse();
    }
}
