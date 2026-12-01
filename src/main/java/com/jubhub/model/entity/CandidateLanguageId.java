package com.jubhub.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
public class CandidateLanguageId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "candidate_id", nullable = false)
    private UUID candidateId;

    @Column(name = "language_id", nullable = false)
    private UUID languageId;
}