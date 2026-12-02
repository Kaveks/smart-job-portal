package com.kaveks.jobservice.repository;

import com.kaveks.jobservice.model.JobCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JobCategoryRepository
        extends JpaRepository<JobCategory, Long> {

    Optional<JobCategory> findByIdAndActiveTrue(Long id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, Long id);

    List<JobCategory> findAllByActiveTrueAndParentIsNullOrderByNameAsc();

    List<JobCategory> findAllByParent_IdAndActiveTrueOrderByNameAsc(Long parentId);

    List<JobCategory> findAllByActiveTrueOrderByNameAsc();
}