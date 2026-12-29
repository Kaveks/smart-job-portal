package com.kaveks.applicationservice.repository;

import com.kaveks.applicationservice.model.Application;
import com.kaveks.commonlib.domain.jobapplication.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends
        JpaRepository<Application, Long>,
        JpaSpecificationExecutor<Application> {

    Page<Application> findByCandidateIdOrderByAppliedAtDesc(
            Long candidateId,
            Pageable pageable
    );

    Page<Application> findByJobIdOrderByAppliedAtDesc(
            Long jobId,
            Pageable pageable
    );

    List<Application> findByCompanyIdOrderByAppliedAtDesc(Long companyId);

    Optional<Application> findByIdAndCandidateId(
            Long applicationId,
            Long candidateId
    );

    Optional<Application> findByIdAndEmployerId(
            Long applicationId,
            Long employerId
    );

    boolean existsByCandidateIdAndJobIdAndStatusNot(
            Long candidateId,
            Long jobId,
            ApplicationStatus status
    );
}