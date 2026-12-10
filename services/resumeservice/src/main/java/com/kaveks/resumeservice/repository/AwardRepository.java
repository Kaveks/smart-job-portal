
package com.kaveks.resumeservice.repository;

import com.kaveks.resumeservice.model.Award;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AwardRepository extends JpaRepository<Award, Long> {

    List<Award> findAllByResume_IdOrderByDisplayOrderAsc(Long resumeId);

    Optional<Award> findByIdAndResume_Id(
            Long awardId,
            Long resumeId
    );
}
