
package com.kaveks.jobservice.repository;

import com.kaveks.commonlib.domain.job.JobStatus;
import com.kaveks.jobservice.model.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>,
        JpaSpecificationExecutor<Job> {

    Page<Job> findByStatus(
            JobStatus status,
            Pageable pageable
    );

    Page<Job> findByCompanyId(Long companyId, Pageable pageable);

    Page<Job> findByCompanyIdAndStatus(
            Long companyId,
            JobStatus status,
            Pageable pageable
    );

    Page<Job> findByStatusAndCategory_Id(JobStatus jobStatus, Long categoryId, Pageable pageable);
    @Query(value = """
    SELECT j.*
    FROM jobs j
    WHERE j.company_id = :companyId
      AND j.category_id = :categoryId
      AND lower(regexp_replace(trim(j.title), '[[:space:]]+', ' ', 'g'))
            = :normalizedTitle
      AND coalesce(lower(trim(j.city)), '') = :city
      AND coalesce(lower(trim(j.county)), '') = :county
      AND coalesce(lower(trim(j.country)), '') = :country
      AND coalesce(lower(trim(j.work_mode)), '') = :workMode
      AND j.status IN ('DRAFT', 'OPEN', 'CLOSED')
    LIMIT 1
    """, nativeQuery = true)
    Optional<Job> findDuplicateJob(
            @Param("companyId") Long companyId,
            @Param("categoryId") Long categoryId,
            @Param("normalizedTitle") String normalizedTitle,
            @Param("city") String city,
            @Param("county") String county,
            @Param("country") String country,
            @Param("workMode") String workMode
    );
}