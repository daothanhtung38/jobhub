package com.jubhub.model.entity;

import com.jubhub.model.enums.LanguageProficiencyLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "candidate_languages",
        indexes = {
                @Index(
                        name = "idx_candidate_languages_language_id",
                        columnList = "language_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateLanguage {

    @EmbeddedId
    private CandidateLanguageId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("candidateId")
    @JoinColumn(
            name = "candidate_id",
            nullable = false
    )
    private CandidateProfile candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("languageId")
    @JoinColumn(
            name = "language_id",
            nullable = false
    )
    private Language language;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "proficiency_level",
            nullable = false,
            length = 30
    )
    private LanguageProficiencyLevel proficiencyLevel;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private Instant updatedAt;
}