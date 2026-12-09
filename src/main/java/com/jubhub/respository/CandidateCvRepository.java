package com.jubhub.respository;

import com.jubhub.model.entity.CandidateCv;
import com.jubhub.model.enums.CvType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface CandidateCvRepository extends JpaRepository<CandidateCv, UUID> {
    Optional<CandidateCv> findByIdAndCandidate_User_IdAndCvType(UUID id, UUID userId, CvType cvType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CandidateCv> findForUpdateByIdAndCandidate_User_IdAndCvType(UUID id, UUID userId, CvType cvType);
}
