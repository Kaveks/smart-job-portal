package com.kaveks.resumeservice.repository;

import com.kaveks.resumeservice.model.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {

    List<Language> findAllByResume_IdOrderByDisplayOrderAsc(Long resumeId);

    Optional<Language> findByIdAndResume_Id(Long languageId, Long resumeId);
}