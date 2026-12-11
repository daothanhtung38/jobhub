package com.jubhub.respository;

import com.jubhub.model.dto.response.CompanyMembershipResponse;
import com.jubhub.model.dto.response.CompanyTeamMemberResponse;
import com.jubhub.model.entity.CompanyRecruiter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface CompanyRecruiterRepository extends JpaRepository<CompanyRecruiter, UUID> {
    @Modifying
    @Query(value = """
            INSERT INTO company_recruiters (id, company_id, recruiter_id)
            VALUES (:id, :companyId, :recruiterId)
            ON CONFLICT (company_id, recruiter_id) DO NOTHING
            """, nativeQuery = true)
    int assign(@Param("id") UUID id, @Param("companyId") UUID companyId, @Param("recruiterId") UUID recruiterId);

    boolean existsByCompanyIdAndRecruiterId(UUID companyId, UUID recruiterId);

    boolean existsByCompanyIdAndRecruiterIdAndCanManageCompanyTrue(UUID companyId, UUID recruiterId);

    Optional<CompanyRecruiter> findByCompanyIdAndRecruiterId(UUID companyId, UUID recruiterId);

    @Query("""
            select count(r) from CompanyRecruiter r join User u on u.id = r.recruiterId
            where r.companyId = :companyId and r.canManageCompany = true and r.recruiterId <> :excludedId
                and u.status = com.jubhub.model.enums.UserStatus.ACTIVE and u.emailVerified = true
            """)
    long countOtherActiveManagers(@Param("companyId") UUID companyId, @Param("excludedId") UUID excludedId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<CompanyRecruiter> findForPostingByCompanyIdAndRecruiterId(UUID companyId, UUID recruiterId);

    @Modifying
    @Query(value = """
            INSERT INTO company_recruiters (id, company_id, recruiter_id, can_publish_jobs, can_manage_company)
            VALUES (:id, :companyId, :recruiterId, :canPublishJobs, :canManageCompany)
            ON CONFLICT (company_id, recruiter_id)
            DO UPDATE SET can_publish_jobs = EXCLUDED.can_publish_jobs, can_manage_company = EXCLUDED.can_manage_company
            """, nativeQuery = true)
    void setMembership(@Param("id") UUID id, @Param("companyId") UUID companyId, @Param("recruiterId") UUID recruiterId,
                       @Param("canPublishJobs") boolean canPublishJobs, @Param("canManageCompany") boolean canManageCompany);

    @Query("""
            select new com.jubhub.model.dto.response.CompanyMembershipResponse(
                c.id, c.name, r.canPublishJobs, r.canManageCompany)
            from CompanyRecruiter r join Company c on c.id = r.companyId
            where r.recruiterId = :recruiterId and c.verified = true
            order by c.name, c.id
            """)
    List<CompanyMembershipResponse> findMemberships(@Param("recruiterId") UUID recruiterId);

    @Query("""
            select new com.jubhub.model.dto.response.CompanyTeamMemberResponse(
                u.id, u.fullName, u.email, r.canPublishJobs, r.canManageCompany)
            from CompanyRecruiter r join User u on u.id = r.recruiterId
            where r.companyId = :companyId
            order by u.fullName, u.id
            """)
    List<CompanyTeamMemberResponse> findTeam(@Param("companyId") UUID companyId);

    @Modifying
    @Query("delete from CompanyRecruiter r where r.companyId = :companyId and r.recruiterId = :recruiterId")
    int remove(@Param("companyId") UUID companyId, @Param("recruiterId") UUID recruiterId);
}
