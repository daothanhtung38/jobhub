package com.jubhub.respository;

import com.jubhub.model.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID>, JpaSpecificationExecutor<Job> {
    @Override
    @EntityGraph(attributePaths = {"company", "industry"})
    Page<Job> findAll(Specification<Job> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"company", "industry"})
    Page<Job> findAll(Specification<Job> spec, Specification<Job> countSpec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"company", "industry"})
    Optional<Job> findOne(Specification<Job> spec);
}
