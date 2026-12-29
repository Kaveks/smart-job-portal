package com.kaveks.applicationservice.repository;

import com.kaveks.applicationservice.model.ApplicationNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationNoteRepository
        extends JpaRepository<ApplicationNote, Long> {

    List<ApplicationNote> findByApplication_IdOrderByCreatedAtAsc(
            Long applicationId
    );

    Optional<ApplicationNote> findByIdAndApplication_Id(
            Long noteId,
            Long applicationId
    );
}