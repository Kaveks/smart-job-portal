
package com.kaveks.resumeservice.repository;

import com.kaveks.resumeservice.model.WorkExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkExperienceRepository
        extends JpaRepository<WorkExperience, Long> {

    List<WorkExperience> findAllByResume_IdOrderByDisplayOrderAsc(
            Long resumeId
    );

    @Query("""
            SELECT we
            FROM WorkExperience we
            JOIN we.resume r
            WHERE we.id = :workExperienceId
              AND r.candidateId = :candidateId
              AND r.active = true
            """)
    Optional<WorkExperience> findOwnedWorkExperience(
            @Param("workExperienceId") Long workExperienceId,
            @Param("candidateId") Long candidateId
    );
}