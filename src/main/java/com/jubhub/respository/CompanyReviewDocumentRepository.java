package com.jubhub.respository;

import com.jubhub.model.entity.CompanyReviewDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CompanyReviewDocumentRepository extends JpaRepository<CompanyReviewDocument, UUID> {
}
