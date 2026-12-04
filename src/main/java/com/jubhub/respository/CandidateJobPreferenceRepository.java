package com.jubhub.respository;

import com.jubhub.model.entity.CandidateJobPreference;
import io.jsonwebtoken.security.Jwks;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CandidateJobPreferenceRepository extends JpaRepository<CandidateJobPreference, UUID> {
    Optional<CandidateJobPreference> findByCandidate_Id(UUID candidateId);
}
