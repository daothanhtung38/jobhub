package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.CompanyInvitationRequest;
import com.jubhub.model.dto.request.CompanyPermissionsRequest;
import com.jubhub.model.dto.response.CompanyInvitationResponse;
import com.jubhub.model.dto.response.CompanyTeamMemberResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.CompanyInvitation;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CompanyInvitationStatus;
import com.jubhub.model.enums.RoleType;
import com.jubhub.respository.CompanyInvitationRepository;
import com.jubhub.respository.CompanyRecruiterRepository;
import com.jubhub.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyTeamService {
    private static final Duration INVITATION_LIFETIME = Duration.ofDays(7);

    private final CompanyRecruiterService access;
    private final CompanyRecruiterRepository members;
    private final CompanyInvitationRepository invitations;
    private final UserRepository users;

    @Transactional(readOnly = true)
    public List<CompanyTeamMemberResponse> listMembers(UUID companyId, UUID managerId) {
        access.requireManagedCompany(companyId, managerId);
        return members.findTeam(companyId);
    }

    @Transactional
    public void updatePermissions(UUID companyId, UUID managerId, UUID recruiterId, CompanyPermissionsRequest request) {
        access.lockManagedCompany(companyId, managerId);
        if (!members.existsByCompanyIdAndRecruiterId(companyId, recruiterId)) {
            throw new DuplicateResourceException("Không tìm thấy thành viên doanh nghiệp", HttpStatus.NOT_FOUND);
        }
        access.assign(companyId, recruiterId, request.canPublishJobs(), request.canManageCompany());
    }

    @Transactional
    public void removeMember(UUID companyId, UUID managerId, UUID recruiterId) {
        access.lockManagedCompany(companyId, managerId);
        access.removeMember(companyId, recruiterId);
    }

    @Transactional
    public CompanyInvitationResponse invite(UUID companyId, UUID managerId, CompanyInvitationRequest request) {
        Company company = access.lockManagedCompany(companyId, managerId);
        String email = normalizeEmail(request.email());
        users.findByEmail(email).ifPresent(user -> {
            if (!user.hasRole(RoleType.ROLE_RECRUITER)) {
                throw conflict("Email đã được dùng cho tài khoản không có vai trò nhà tuyển dụng");
            }
            if (members.existsByCompanyIdAndRecruiterId(companyId, user.getId())) {
                throw conflict("Nhà tuyển dụng đã là thành viên doanh nghiệp");
            }
        });
        Instant now = Instant.now();
        invitations.findByCompany_IdAndEmailAndStatus(companyId, email, CompanyInvitationStatus.PENDING)
                .ifPresent(old -> {
                    if (old.effectiveStatus(now) == CompanyInvitationStatus.PENDING) {
                        throw conflict("Đã có lời mời đang chờ cho địa chỉ email này");
                    }
                    old.setStatus(CompanyInvitationStatus.EXPIRED);
                    invitations.flush();
                });

        CompanyInvitation invitation = invitations.saveAndFlush(CompanyInvitation.builder()
                .company(company)
                .email(email)
                .invitedBy(managerId)
                .canPublishJobs(Boolean.TRUE.equals(request.canPublishJobs()))
                .expiresAt(now.plus(INVITATION_LIFETIME))
                .build());
        return toResponse(invitation, now);
    }

    @Transactional(readOnly = true)
    public PageResponse<CompanyInvitationResponse> companyInvitations(UUID companyId, UUID managerId, int page, int size) {
        access.requireManagedCompany(companyId, managerId);
        Instant now = Instant.now();
        return PageResponse.from(invitations.findByCompany_Id(companyId, paging(page, size))
                .map(item -> toResponse(item, now)));
    }

    @Transactional(readOnly = true)
    public PageResponse<CompanyInvitationResponse> myInvitations(User user, int page, int size) {
        Instant now = Instant.now();
        return PageResponse.from(invitations.findByEmail(normalizeEmail(user.getEmail()), paging(page, size))
                .map(item -> toResponse(item, now)));
    }

    @Transactional
    public void revoke(UUID companyId, UUID managerId, UUID invitationId) {
        access.lockManagedCompany(companyId, managerId);
        CompanyInvitation invitation = invitations.findByIdAndCompany_Id(invitationId, companyId)
                .orElseThrow(this::invitationNotFound);
        transition(invitation, CompanyInvitationStatus.REVOKED, Instant.now());
    }

    @Transactional
    public CompanyInvitationResponse accept(User recipient, UUID invitationId) {
        CompanyInvitation invitation = lockInvitation(recipient, invitationId);
        Instant now = Instant.now();
        if (invitation.getStatus() != CompanyInvitationStatus.ACCEPTED) {
            transition(invitation, CompanyInvitationStatus.ACCEPTED, now);
            UUID companyId = invitation.getCompany().getId();
            access.requireManager(companyId, invitation.getInvitedBy());
            access.checkEligibleRecruiter(invitation.getInvitedBy());
            if (!members.existsByCompanyIdAndRecruiterId(companyId, recipient.getId())) {
                access.assign(companyId, recipient.getId(), invitation.isCanPublishJobs(), false);
            }
        }
        return toResponse(invitation, now);
    }

    @Transactional
    public CompanyInvitationResponse decline(User recipient, UUID invitationId) {
        CompanyInvitation invitation = lockInvitation(recipient, invitationId);
        Instant now = Instant.now();
        transition(invitation, CompanyInvitationStatus.DECLINED, now);
        return toResponse(invitation, now);
    }

    private CompanyInvitation lockInvitation(User recipient, UUID invitationId) {
        String email = normalizeEmail(recipient.getEmail());
        UUID companyId = invitations.findCompanyIdForRecipient(invitationId, email)
                .orElseThrow(this::invitationNotFound);
        access.lockVerifiedCompany(companyId);
        return invitations.findByIdAndEmail(invitationId, email).orElseThrow(this::invitationNotFound);
    }

    private void transition(CompanyInvitation invitation, CompanyInvitationStatus next, Instant now) {
        if (invitation.getStatus() == next) {
            return;
        }
        if (invitation.effectiveStatus(now) != CompanyInvitationStatus.PENDING) {
            throw conflict("Lời mời đã được xử lý hoặc đã hết hạn");
        }
        invitation.setStatus(next);
    }

    private CompanyInvitationResponse toResponse(CompanyInvitation invitation, Instant now) {
        return new CompanyInvitationResponse(invitation.getId(), invitation.getCompany().getId(),
                invitation.getCompany().getName(), invitation.getEmail(), invitation.isCanPublishJobs(),
                invitation.effectiveStatus(now), invitation.getExpiresAt(), invitation.getCreatedAt());
    }

    private PageRequest paging(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private DuplicateResourceException invitationNotFound() {
        return new DuplicateResourceException("Không tìm thấy lời mời", HttpStatus.NOT_FOUND);
    }

    private DuplicateResourceException conflict(String message) {
        return new DuplicateResourceException(message, HttpStatus.CONFLICT);
    }
}
