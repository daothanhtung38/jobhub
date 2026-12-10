package com.jubhub.respository;

import com.jubhub.model.entity.CandidateCv;
import com.jubhub.model.enums.CvType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateCvRepository extends JpaRepository<CandidateCv, UUID> {
    String RECRUITER_VISIBLE_CVS = """
            select cv from CandidateCv cv
            where cv.isSearchable = true
              and cv.candidate.isSearchable = true
              and cv.candidate.profileVisibility in (
                  com.jubhub.model.enums.ProfileVisibility.PUBLIC,
                  com.jubhub.model.enums.ProfileVisibility.RECRUITERS_ONLY
              )
              and cv.candidate.user.status = com.jubhub.model.enums.UserStatus.ACTIVE
            """;

    List<CandidateCv> findByCandidate_User_IdOrderByCreatedAtDescIdDesc(UUID userId);

    List<CandidateCv> findByCandidate_User_IdAndTargetPositionIgnoreCaseOrderByCreatedAtDescIdDesc(
            UUID userId, String targetPosition);

    Optional<CandidateCv> findByIdAndCandidate_User_IdAndCvType(UUID id, UUID userId, CvType cvType);

    Optional<CandidateCv> findByIdAndCandidate_User_Id(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CandidateCv> findForUpdateByIdAndCandidate_User_IdAndCvType(UUID id, UUID userId, CvType cvType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CandidateCv> findForUpdateByIdAndCandidate_User_Id(UUID id, UUID userId);

    @Query(RECRUITER_VISIBLE_CVS)
    Page<CandidateCv> findRecruiterVisibleCvs(Pageable pageable);

    @Query(RECRUITER_VISIBLE_CVS + " and cv.id = :id and cv.cvType = :cvType")
    Optional<CandidateCv> findRecruiterVisibleCv(@Param("id") UUID id, @Param("cvType") CvType cvType);
}
