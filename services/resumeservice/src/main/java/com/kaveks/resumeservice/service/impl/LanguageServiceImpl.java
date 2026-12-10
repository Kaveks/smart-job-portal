package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.dto.resume.LanguageRequest;
import com.kaveks.commonlib.dto.resume.LanguageResponse;
import com.kaveks.commonlib.dto.resume.LanguageUpdateRequest;
import com.kaveks.resumeservice.mapper.LanguageMapper;
import com.kaveks.resumeservice.model.Language;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.repository.LanguageRepository;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.service.LanguageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LanguageServiceImpl implements LanguageService {

    private final LanguageRepository languageRepository;
    private final ResumeRepository resumeRepository;
    private final LanguageMapper languageMapper;

    @Override
    public LanguageResponse addLanguage(
            Long resumeId,
            Long candidateId,
            LanguageRequest request
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        Language language = languageMapper.toEntity(request, resume);

        Language savedLanguage = languageRepository.save(language);

        return languageMapper.toResponse(savedLanguage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LanguageResponse> getResumeLanguages(
            Long resumeId,
            Long candidateId
    ) {
        getOwnedResume(resumeId, candidateId);

        return languageRepository
                .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                .stream()
                .map(languageMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LanguageResponse getLanguageById(
            Long languageId,
            Long candidateId
    ) {
        Language language = getOwnedLanguage(languageId, candidateId);

        return languageMapper.toResponse(language);
    }

    @Override
    public LanguageResponse updateLanguage(
            Long languageId,
            Long candidateId,
            LanguageUpdateRequest request
    ) {
        Language language = getOwnedLanguage(languageId, candidateId);

        languageMapper.updateLanguage(language, request);

        Language updatedLanguage = languageRepository.save(language);

        return languageMapper.toResponse(updatedLanguage);
    }

    @Override
    public void deleteLanguage(
            Long languageId,
            Long candidateId
    ) {
        Language language = getOwnedLanguage(languageId, candidateId);

        languageRepository.delete(language);
    }

    private Resume getOwnedResume(
            Long resumeId,
            Long candidateId
    ) {
        return resumeRepository
                .findByIdAndCandidateIdAndActiveTrue(resumeId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resume not found"
                ));
    }

    private Language getOwnedLanguage(
            Long languageId,
            Long candidateId
    ) {
        Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Language not found"
                ));

        getOwnedResume(language.getResume().getId(), candidateId);

        return language;
    }
}