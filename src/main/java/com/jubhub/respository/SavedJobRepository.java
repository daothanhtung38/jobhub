package com.jubhub.respository;

import com.jubhub.model.entity.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SavedJobRepository extends JpaRepository<SavedJob, UUID> {
    boolean existsByUser_IdAndJob_Id(UUID userId, UUID jobId);

    @Query("""
            select s.job.id
            from SavedJob s
            where s.user.id = :userId and s.job.id in :jobIds
            """)
    List<UUID> findSavedJobIds(@Param("userId") UUID userId, @Param("jobIds") Collection<UUID> jobIds);

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO saved_jobs (id, user_id, job_id, created_at)
            VALUES (:id, :userId, :jobId, CURRENT_TIMESTAMP)
            ON CONFLICT (user_id, job_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("id") UUID id, @Param("userId") UUID userId, @Param("jobId") UUID jobId);

    @Transactional
    @Modifying
    @Query("""
            delete from SavedJob s
            where s.user.id = :userId and s.job.id = :jobId
            """)
    int deleteSavedJob(@Param("userId") UUID userId, @Param("jobId") UUID jobId);
}
