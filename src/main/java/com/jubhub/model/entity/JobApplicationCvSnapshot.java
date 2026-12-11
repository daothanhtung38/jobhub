package com.jubhub.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "job_application_cv_snapshots")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationCvSnapshot {
    @Id
    @Column(name = "application_id", nullable = false, updatable = false)
    private UUID applicationId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content_json", updatable = false, columnDefinition = "JSONB")
    private String contentJson;

    @Column(name = "pdf_content", updatable = false, columnDefinition = "BYTEA")
    private byte[] pdfContent;
}
