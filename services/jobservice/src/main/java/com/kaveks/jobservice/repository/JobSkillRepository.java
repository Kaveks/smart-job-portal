package com.kaveks.jobservice.repository;

import com.kaveks.jobservice.model.JobSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobSkillRepository extends JpaRepository<JobSkill, Long> {

    Optional<JobSkill> findByIdAndActiveTrue(Long id);

    Optional<JobSkill> findByNameIgnoreCase(String name);

    Optional<JobSkill> findBySlugIgnoreCase(String slug);

    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, Long id);

    List<JobSkill> findAllByActiveTrue();

    List<JobSkill> findAllByActiveTrueOrderByNameAsc();

    List<JobSkill> findAllByCategoryAndActiveTrueOrderByNameAsc(
            com.kaveks.commonlib.domain.job.SkillCategory category
    );
}