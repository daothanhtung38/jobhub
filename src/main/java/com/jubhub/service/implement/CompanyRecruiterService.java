package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.CompanyRecruiter;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.RoleType;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.respository.CompanyInvitationRepository;
import com.jubhub.respository.CompanyRecruiterRepository;
import com.jubhub.respository.CompanyRepository;
import com.jubhub.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyRecruiterService {
    private final CompanyRecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CompanyInvitationRepository invitations;

    @Transactional
    public void assign(UUID companyId, UUID recruiterId, Boolean canPublishJobs, Boolean canManageCompany) {
        lockVerifiedCompany(companyId);
        checkEligibleRecruiter(recruiterId);
        CompanyRecruiter existing = recruiterRepository.findByCompanyIdAndRecruiterId(companyId, recruiterId).orElse(null);
        boolean publish = canPublishJobs != null ? canPublishJobs : existing != null && existing.isCanPublishJobs();
        boolean manage = canManageCompany != null ? canManageCompany : existing != null && existing.isCanManageCompany();
        if (existing != null && existing.isCanManageCompany() && !manage) {
            requireAnotherManager(companyId, recruiterId);
        }
        recruiterRepository.setMembership(UUID.randomUUID(), companyId, recruiterId, publish, manage);
    }

    @Transactional
    public void remove(UUID companyId, UUID recruiterId) {
        lockVerifiedCompany(companyId);
        removeMember(companyId, recruiterId);
    }

    Company requireManagedCompany(UUID companyId, UUID managerId) {
        requireManager(companyId, managerId);
        return companyRepository.findByIdAndVerifiedTrue(companyId)
                .orElseThrow(this::companyNotFound);
    }

    Company lockManagedCompany(UUID companyId, UUID managerId) {
        Company company = lockVerifiedCompany(companyId);
        requireManager(companyId, managerId);
        return company;
    }

    Company lockVerifiedCompany(UUID companyId) {
        return companyRepository.findForUpdateById(companyId)
                .filter(company -> Boolean.TRUE.equals(company.getVerified()))
                .orElseThrow(this::companyNotFound);
    }

    void requireManager(UUID companyId, UUID userId) {
        if (!recruiterRepository.existsByCompanyIdAndRecruiterIdAndCanManageCompanyTrue(companyId, userId)) {
            throw new DuplicateResourceException("Bạn chưa có quyền quản lý doanh nghiệp này", HttpStatus.FORBIDDEN);
        }
    }

    void removeMember(UUID companyId, UUID recruiterId) {
        if (recruiterRepository.existsByCompanyIdAndRecruiterIdAndCanManageCompanyTrue(companyId, recruiterId)) {
            requireAnotherManager(companyId, recruiterId);
        }
        if (recruiterRepository.remove(companyId, recruiterId) > 0) {
            userRepository.findById(recruiterId).ifPresent(user -> invitations.revokePendingForRecipient(
                    companyId, user.getEmail().strip().toLowerCase(Locale.ROOT), Instant.now()));
        }
    }

    void requireAnotherManager(UUID companyId, UUID recruiterId) {
        if (recruiterRepository.countOtherActiveManagers(companyId, recruiterId) == 0) {
            throw new DuplicateResourceException("Doanh nghiệp cần giữ ít nhất một quản lý đang hoạt động",
                    HttpStatus.CONFLICT);
        }
    }

    User checkEligibleRecruiter(UUID recruiterId) {
        User user = userRepository.findById(recruiterId)
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy tài khoản", HttpStatus.NOT_FOUND));
        if (!user.hasRole(RoleType.ROLE_RECRUITER) || user.requiresRecruiterEmailVerification()
                || user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Cần tài khoản nhà tuyển dụng đang hoạt động và đã xác minh email");
        }
        return user;
    }

    private DuplicateResourceException companyNotFound() {
        return new DuplicateResourceException("Không tìm thấy doanh nghiệp đã xác minh", HttpStatus.NOT_FOUND);
    }
}
