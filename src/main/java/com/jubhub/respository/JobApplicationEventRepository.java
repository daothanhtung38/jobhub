package com.jubhub.respository;

import com.jubhub.model.entity.JobApplicationEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobApplicationEventRepository extends JpaRepository<JobApplicationEvent, UUID> {
    List<JobApplicationEvent> findByApplication_IdOrderByCreatedAtAscIdAsc(UUID applicationId);

    @EntityGraph(attributePaths = "application")
    Page<JobApplicationEvent> findByApplication_Applicant_Id(UUID applicantId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<JobApplicationEvent> findForUpdateByIdAndApplication_Applicant_Id(UUID id, UUID applicantId);
}
