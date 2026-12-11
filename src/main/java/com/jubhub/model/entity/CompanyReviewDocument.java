package com.jubhub.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "company_review_documents")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyReviewDocument {
    @Id
    @Column(name = "request_id")
    private UUID requestId;

    @Column(name = "pdf_content", nullable = false, columnDefinition = "BYTEA", updatable = false)
    private byte[] pdfContent;
}
