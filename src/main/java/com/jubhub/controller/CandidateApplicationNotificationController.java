package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.response.JobApplicationNotificationResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.JobApplicationService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Tag(name = "Thông báo ứng tuyển")
@RequestMapping("/api/candidates/application-notifications")
@RequiredArgsConstructor
public class CandidateApplicationNotificationController {
    private final JobApplicationService service;

    @GetMapping
    public ApiResponse<PageResponse<JobApplicationNotificationResponse>> list(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy thông báo ứng tuyển thành công",
                service.notifications(principal.getUser().getId(), page, size));
    }

    @PutMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> markRead(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID notificationId) {
        service.markNotificationRead(principal.getUser().getId(), notificationId);
        return ResponseEntity.noContent().build();
    }
}
