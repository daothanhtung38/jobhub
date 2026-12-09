package com.jubhub.respository;

import com.jubhub.model.entity.CandidateLanguage;
import com.jubhub.model.entity.CandidateLanguageId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CandidateLanguageRepository extends JpaRepository<CandidateLanguage, CandidateLanguageId> {

    @EntityGraph(attributePaths = {"language"})
    List<CandidateLanguage> findByCandidateIdOrderByCreatedAtDesc(UUID candidateId);

    @EntityGraph(attributePaths = {"language"})
    List<CandidateLanguage> findByCandidate_IdOrderByLanguage_NameAsc(UUID candidateId);

    @Override
    @EntityGraph(attributePaths = {"language"})
    Optional<CandidateLanguage> findById(CandidateLanguageId id);
}
