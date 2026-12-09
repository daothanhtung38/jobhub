package com.jubhub.respository;

import com.jubhub.model.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LanguageRepository extends JpaRepository<Language, UUID> {
    boolean existsByCodeIgnoreCase(String code);

    List<Language> findAllByOrderByNameAsc();
}
