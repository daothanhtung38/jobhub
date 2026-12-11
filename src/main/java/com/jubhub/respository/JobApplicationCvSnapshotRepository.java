package com.jubhub.respository;

import com.jubhub.model.entity.JobApplicationCvSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JobApplicationCvSnapshotRepository extends JpaRepository<JobApplicationCvSnapshot, UUID> {
}
