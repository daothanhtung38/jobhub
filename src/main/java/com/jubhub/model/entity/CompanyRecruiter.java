package com.jubhub.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "company_recruiters", uniqueConstraints = @UniqueConstraint(
        name = "uq_company_recruiters_company_recruiter", columnNames = {"company_id", "recruiter_id"}))
@Getter
@NoArgsConstructor
public class CompanyRecruiter {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(name = "recruiter_id", nullable = false)
    private UUID recruiterId;

    @Column(name = "can_publish_jobs", nullable = false)
    private boolean canPublishJobs;

    @Column(name = "can_manage_company", nullable = false)
    private boolean canManageCompany;
}
