package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.model.dto.request.CompanyInvitationRequest;
import com.jubhub.model.dto.request.CompanyPermissionsRequest;
import com.jubhub.model.dto.response.CompanyInvitationResponse;
import com.jubhub.model.dto.response.CompanyTeamMemberResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.service.implement.CompanyTeamService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recruiters")
@RequiredArgsConstructor
@Tag(name = "Nhân sự và lời mời doanh nghiệp")
public class RecruiterCompanyTeamController {
    private final CompanyTeamService service;

    @GetMapping("/companies/{companyId}/recruiters")
    public ApiResponse<List<CompanyTeamMemberResponse>> members(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId) {
        return ApiResponse.success("Lấy danh sách nhà tuyển dụng của doanh nghiệp",
                service.listMembers(companyId, principal.getUser().getId()));
    }

    @PutMapping("/companies/{companyId}/recruiters/{recruiterId}/permissions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePermissions(@Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
                                  @PathVariable UUID companyId, @PathVariable UUID recruiterId,
                                  @Valid @RequestBody CompanyPermissionsRequest request) {
        service.updatePermissions(companyId, principal.getUser().getId(), recruiterId, request);
    }

    @DeleteMapping("/companies/{companyId}/recruiters/{recruiterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
                             @PathVariable UUID companyId, @PathVariable UUID recruiterId) {
        service.removeMember(companyId, principal.getUser().getId(), recruiterId);
    }

    @PostMapping("/companies/{companyId}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CompanyInvitationResponse> invite(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId, @Valid @RequestBody CompanyInvitationRequest request) {
        return ApiResponse.<CompanyInvitationResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Đã tạo lời mời tham gia doanh nghiệp")
                .data(service.invite(companyId, principal.getUser().getId(), request))
                .build();
    }

    @GetMapping("/companies/{companyId}/invitations")
    public ApiResponse<PageResponse<CompanyInvitationResponse>> companyInvitations(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID companyId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy lời mời của doanh nghiệp",
                service.companyInvitations(companyId, principal.getUser().getId(), page, size));
    }

    @DeleteMapping("/companies/{companyId}/invitations/{invitationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
                       @PathVariable UUID companyId, @PathVariable UUID invitationId) {
        service.revoke(companyId, principal.getUser().getId(), invitationId);
    }

    @GetMapping("/company-invitations")
    public ApiResponse<PageResponse<CompanyInvitationResponse>> myInvitations(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success("Lấy lời mời gửi đến tài khoản của bạn",
                service.myInvitations(principal.getUser(), page, size));
    }

    @PutMapping("/company-invitations/{invitationId}/accept")
    public ApiResponse<CompanyInvitationResponse> accept(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID invitationId) {
        return ApiResponse.success("Đã chấp nhận lời mời", service.accept(principal.getUser(), invitationId));
    }

    @PutMapping("/company-invitations/{invitationId}/decline")
    public ApiResponse<CompanyInvitationResponse> decline(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID invitationId) {
        return ApiResponse.success("Đã từ chối lời mời", service.decline(principal.getUser(), invitationId));
    }
}
