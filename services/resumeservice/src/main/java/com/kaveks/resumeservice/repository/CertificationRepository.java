package com.kaveks.resumeservice.repository;

import com.kaveks.resumeservice.model.Certification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificationRepository
        extends JpaRepository<Certification, Long> {

    List<Certification> findAllByResume_IdOrderByDisplayOrderAsc(
            Long resumeId
    );

    Optional<Certification> findByIdAndResume_Id(
            Long certificationId,
            Long resumeId
    );
}