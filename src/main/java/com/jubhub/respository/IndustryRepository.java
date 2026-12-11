package com.jubhub.respository;

import com.jubhub.model.entity.Industry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IndustryRepository extends JpaRepository<Industry, UUID> {
}
