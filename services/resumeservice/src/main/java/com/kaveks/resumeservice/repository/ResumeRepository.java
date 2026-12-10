
package com.kaveks.resumeservice.repository;

import com.kaveks.resumeservice.model.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Optional<Resume> findByIdAndCandidateIdAndActiveTrue(Long id, Long candidateId);

    List<Resume> findAllByCandidateIdAndActiveTrueOrderByUpdatedAtDesc(Long candidateId);

    Optional<Resume> findByCandidateIdAndIsDefaultTrue(Long candidateId);

    boolean existsByCandidateIdAndIsDefaultTrue(Long candidateId);

}
