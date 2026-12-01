package com.jubhub.respository;

import com.jubhub.model.entity.CandidateProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateProjectRepository extends JpaRepository<CandidateProject, UUID> {

    // Lấy danh sách dự án của ứng viên
    List<CandidateProject> findByCandidateIdOrderByStartDateDesc(
            UUID candidateId
    );

    // Tìm dự án thuộc ứng viên
    Optional<CandidateProject> findByIdAndCandidateId(
            UUID id,
            UUID candidateId
    );
}
