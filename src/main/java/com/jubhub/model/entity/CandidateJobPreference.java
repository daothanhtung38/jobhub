package com.jubhub.model.entity;

import com.jubhub.model.enums.EmploymentType;
import com.jubhub.model.enums.JobLevel;
import com.jubhub.model.enums.WorkMode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "candidate_job_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateJobPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(
            name = "id",
            nullable = false,
            updatable = false
    )
    private UUID id;

    // Hồ sơ ứng viên
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "candidate_id",
            nullable = false,
            unique = true
    )
    private CandidateProfile candidate;

    // Vị trí mong muốn
    @Column(name = "preferred_job_title", length = 255)
    private String preferredJobTitle;

    // Mức lương tối thiểu
    @Column(
            name = "expected_salary_min",
            precision = 15,
            scale = 2
    )
    private BigDecimal expectedSalaryMin;

    // Mức lương tối đa
    @Column(
            name = "expected_salary_max",
            precision = 15,
            scale = 2
    )
    private BigDecimal expectedSalaryMax;

    // Đơn vị tiền tệ
    @Builder.Default
    @Column(
            name = "salary_currency",
            nullable = false,
            length = 3
    )
    private String salaryCurrency = "VND";

    // Lương thỏa thuận
    @Builder.Default
    @Column(
            name = "salary_negotiable",
            nullable = false
    )
    private Boolean salaryNegotiable = false;


    // ==================== LOCATION ====================

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "candidate_preferred_locations",
            joinColumns = @JoinColumn(name = "preference_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {
                            "preference_id",
                            "province_code"
                    }
            )
    )
    @Column(
            name = "province_code",
            nullable = false,
            length = 20
    )
    @Builder.Default
    private Set<String> preferredLocations = new HashSet<>();


    // ==================== EMPLOYMENT TYPE ====================

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "candidate_preferred_employment_types",
            joinColumns = @JoinColumn(name = "preference_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {
                            "preference_id",
                            "employment_type"
                    }
            )
    )
    @Enumerated(EnumType.STRING)
    @Column(
            name = "employment_type",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private Set<EmploymentType> employmentTypes = new HashSet<>();


    // ==================== WORK MODE ====================

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "candidate_preferred_work_modes",
            joinColumns = @JoinColumn(name = "preference_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {
                            "preference_id",
                            "work_mode"
                    }
            )
    )
    @Enumerated(EnumType.STRING)
    @Column(
            name = "work_mode",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private Set<WorkMode> workModes = new HashSet<>();


    // ==================== JOB LEVEL ====================

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "candidate_preferred_job_levels",
            joinColumns = @JoinColumn(name = "preference_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {
                            "preference_id",
                            "job_level"
                    }
            )
    )
    @Enumerated(EnumType.STRING)
    @Column(
            name = "job_level",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private Set<JobLevel> jobLevels = new HashSet<>();


    // ==================== TIMESTAMP ====================

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
