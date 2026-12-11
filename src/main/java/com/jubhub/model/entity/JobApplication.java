package com.jubhub.model.entity;

import com.jubhub.model.enums.CvType;
import com.jubhub.model.enums.JobApplicationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "job_applications", uniqueConstraints = @UniqueConstraint(
        name = "uq_job_applications_applicant_job", columnNames = {"applicant_id", "job_id"}))
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false, updatable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false, updatable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id", nullable = false, updatable = false)
    private User applicant;

    @Column(name = "job_title", nullable = false, updatable = false, length = 255)
    private String jobTitle;

    @Column(name = "company_name", nullable = false, updatable = false, length = 255)
    private String companyName;

    @Column(name = "applicant_name", nullable = false, updatable = false, length = 150)
    private String applicantName;

    @Column(name = "cover_letter", updatable = false, columnDefinition = "TEXT")
    private String coverLetter;

    // Giữ ID nguồn để đối chiếu lịch sử ngay cả khi CV nguồn đã bị xóa.
    @Column(name = "source_cv_id", nullable = false, updatable = false)
    private UUID sourceCvId;

    @Enumerated(EnumType.STRING)
    @Column(name = "cv_type", nullable = false, updatable = false, length = 20)
    private CvType cvType;

    @Column(name = "cv_title", nullable = false, updatable = false, length = 255)
    private String cvTitle;

    @Column(name = "cv_target_position", updatable = false, length = 255)
    private String cvTargetPosition;

    @Column(name = "cv_template_id", updatable = false)
    private UUID cvTemplateId;

    @Column(name = "cv_file_name", updatable = false, length = 255)
    private String cvFileName;

    @Builder.Default
    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobApplicationStatus status = JobApplicationStatus.APPLIED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
