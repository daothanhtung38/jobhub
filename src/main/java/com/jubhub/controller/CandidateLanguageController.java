package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CandidateLanguageCreateRequest;
import com.jubhub.model.dto.request.CandidateLanguageUpdateRequest;
import com.jubhub.model.dto.response.CandidateLanguageResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.interfaces.CandidateLanguageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Candidate Language", description = "Quản lý ngoại ngữ của ứng viên")
@RestController
@RequestMapping("/api/candidates/languages")
@RequiredArgsConstructor
public class CandidateLanguageController {

    private final CandidateLanguageService candidateLanguageService;

    @Operation(summary = "Lấy danh sách ngoại ngữ", description = "Lấy danh sách ngoại ngữ của ứng viên đang đăng nhập")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CandidateLanguageResponse>>> getLanguages(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<CandidateLanguageResponse> response = candidateLanguageService.getLanguages(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách ngoại ngữ thành công", response));
    }

    @Operation(summary = "Thêm ngoại ngữ", description = "Thêm một ngoại ngữ vào hồ sơ ứng viên đang đăng nhập")
    @PostMapping
    public ResponseEntity<ApiResponse<CandidateLanguageResponse>> addLanguage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CandidateLanguageCreateRequest request
    ) {
        CandidateLanguageResponse response = candidateLanguageService.addLanguage(userDetails.getUser(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm ngoại ngữ thành công", response));
    }

    @Operation(summary = "Cập nhật trình độ ngoại ngữ", description = "Cập nhật trình độ ngoại ngữ trong hồ sơ ứng viên")
    @PutMapping("/{languageId}")
    public ResponseEntity<ApiResponse<CandidateLanguageResponse>> updateLanguage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("languageId") UUID languageId,
            @Valid @RequestBody CandidateLanguageUpdateRequest request
    ) {
        CandidateLanguageResponse response = candidateLanguageService.updateLanguage(userDetails.getUser(), languageId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trình độ ngoại ngữ thành công", response));
    }

    @Operation(summary = "Xóa ngoại ngữ", description = "Xóa một ngoại ngữ khỏi hồ sơ ứng viên")
    @DeleteMapping("/{languageId}")
    public ResponseEntity<ApiResponse<Void>> deleteLanguage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable("languageId") UUID languageId
    ) {
        candidateLanguageService.deleteLanguage(userDetails.getUser(), languageId);
        return ResponseEntity.ok(ApiResponse.success("Xóa ngoại ngữ thành công", null));
    }
}
