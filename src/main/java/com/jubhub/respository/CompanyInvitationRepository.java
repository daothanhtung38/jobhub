package com.jubhub.respository;

import com.jubhub.model.entity.CompanyInvitation;
import com.jubhub.model.enums.CompanyInvitationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface CompanyInvitationRepository extends JpaRepository<CompanyInvitation, UUID> {
    Optional<CompanyInvitation> findByCompany_IdAndEmailAndStatus(
            UUID companyId, String email, CompanyInvitationStatus status);

    Optional<CompanyInvitation> findByIdAndCompany_Id(UUID id, UUID companyId);

    Optional<CompanyInvitation> findByIdAndEmail(UUID id, String email);

    @Query("select i.company.id from CompanyInvitation i where i.id = :id and i.email = :email")
    Optional<UUID> findCompanyIdForRecipient(@Param("id") UUID id, @Param("email") String email);

    @EntityGraph(attributePaths = "company")
    Page<CompanyInvitation> findByEmail(String email, Pageable pageable);

    @EntityGraph(attributePaths = "company")
    Page<CompanyInvitation> findByCompany_Id(UUID companyId, Pageable pageable);

    @Modifying
    @Query("""
            update CompanyInvitation i
            set i.status = com.jubhub.model.enums.CompanyInvitationStatus.REVOKED
            where i.company.id = :companyId and i.email = :email
                and i.status = com.jubhub.model.enums.CompanyInvitationStatus.PENDING and i.expiresAt > :now
            """)
    void revokePendingForRecipient(@Param("companyId") UUID companyId, @Param("email") String email,
                                   @Param("now") Instant now);
}
