package com.jubhub.respository;

import com.jubhub.model.entity.CandidateCertification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateCertificationRepository extends JpaRepository<CandidateCertification, UUID> {
    // Lấy danh sách chứng chỉ của ứng viên
    // Sắp xếp theo ngày cấp mới nhất
    List<CandidateCertification>
    findByCandidate_IdOrderByIssuedAtDesc(UUID candidateId);

    // Tìm chứng chỉ theo ID và kiểm tra quyền sở hữu
    Optional<CandidateCertification> findByIdAndCandidate_Id(
            UUID id,
            UUID candidateId
    );
}
