package com.jubhub.service;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.CompanyInvitationRequest;
import com.jubhub.model.dto.request.CompanyPermissionsRequest;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CompanyInvitationStatus;
import com.jubhub.model.enums.RoleType;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.respository.CompanyRecruiterRepository;
import com.jubhub.respository.RoleRepository;
import com.jubhub.service.implement.CompanyRecruiterService;
import com.jubhub.service.implement.CompanyTeamService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@SpringBootTest
@Transactional
class CompanyTeamServiceTest {
    @Autowired private CompanyTeamService team;
    @Autowired private CompanyRecruiterService access;
    @Autowired private CompanyRecruiterRepository memberships;
    @Autowired private RoleRepository roles;
    @Autowired private EntityManager entityManager;

    @Test
    void invitationGrantsOnlyTheAddressedRecruiterAccessToTheInvitingCompany() {
        User manager = recruiter();
        User recipient = recruiter();
        User outsider = recruiter();
        Company company = company();
        Company otherCompany = company();
        access.assign(company.getId(), manager.getId(), false, true);

        var invite = team.invite(company.getId(), manager.getId(), new CompanyInvitationRequest(recipient.getEmail(), true));
        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> team.accept(outsider, invite.id()))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));

        assertThat(team.accept(recipient, invite.id()).status()).isEqualTo(CompanyInvitationStatus.ACCEPTED);
        var member = memberships.findByCompanyIdAndRecruiterId(company.getId(), recipient.getId()).orElseThrow();
        assertThat(member.isCanPublishJobs()).isTrue();
        assertThat(member.isCanManageCompany()).isFalse();
        assertThat(memberships.existsByCompanyIdAndRecruiterId(otherCompany.getId(), recipient.getId())).isFalse();
    }

    @Test
    void lastManagerMustDelegateBeforeLeavingCompany() {
        User manager = recruiter();
        User successor = recruiter();
        Company company = company();
        UUID companyId = company.getId();
        access.assign(companyId, manager.getId(), true, true);
        access.assign(companyId, successor.getId(), false, false);

        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> team.removeMember(companyId, manager.getId(), manager.getId()))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT));

        team.updatePermissions(companyId, manager.getId(), successor.getId(), new CompanyPermissionsRequest(false, true));
        team.removeMember(companyId, manager.getId(), manager.getId());
        assertThat(memberships.findTeam(companyId)).singleElement().satisfies(member -> {
            assertThat(member.recruiterId()).isEqualTo(successor.getId());
            assertThat(member.canManageCompany()).isTrue();
            assertThat(member.canPublishJobs()).isFalse();
        });
    }

    @Test
    void pendingInvitationCannotRestoreMembershipRemovedByManager() {
        User manager = recruiter();
        User recipient = recruiter();
        Company company = company();
        UUID companyId = company.getId();
        access.assign(companyId, manager.getId(), false, true);
        var invite = team.invite(companyId, manager.getId(), new CompanyInvitationRequest(recipient.getEmail(), true));

        access.assign(companyId, recipient.getId(), false, false);
        team.removeMember(companyId, manager.getId(), recipient.getId());
        entityManager.clear();

        assertThat(team.myInvitations(recipient, 0, 10).getContent()).singleElement()
                .satisfies(item -> assertThat(item.status()).isEqualTo(CompanyInvitationStatus.REVOKED));
        assertThatExceptionOfType(DuplicateResourceException.class)
                .isThrownBy(() -> team.accept(recipient, invite.id()))
                .satisfies(error -> assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        assertThat(memberships.existsByCompanyIdAndRecruiterId(companyId, recipient.getId())).isFalse();
    }

    private User recruiter() {
        User user = User.builder()
                .email(UUID.randomUUID() + "@example.test")
                .fullName("Company team test")
                .passwordHash("unused-in-test")
                .emailVerified(true)
                .status(UserStatus.ACTIVE)
                .roles(Set.of(roles.findByName(RoleType.ROLE_RECRUITER).orElseThrow()))
                .build();
        entityManager.persist(user);
        return user;
    }

    private Company company() {
        Company company = Company.builder().name("Company team test").verified(true).build();
        entityManager.persist(company);
        entityManager.flush();
        return company;
    }
}
