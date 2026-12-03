
package com.kaveks.jobservice.repository;

import com.kaveks.jobservice.model.JobTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobTagRepository extends JpaRepository<JobTag, Long> {

    List<JobTag> findAllByActiveTrue();

    Optional<JobTag> findByIdAndActiveTrue(Long id);

    Optional<JobTag> findByNameIgnoreCase(String name);

    Optional<JobTag> findBySlugIgnoreCase(String slug);

    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, Long id);
}
