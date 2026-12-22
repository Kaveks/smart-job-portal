package com.kaveks.resumeservice.service;

import com.kaveks.commonlib.dto.resume.LanguageRequest;
import com.kaveks.commonlib.dto.resume.LanguageResponse;
import com.kaveks.commonlib.dto.resume.LanguageUpdateRequest;

import java.util.List;

public interface LanguageService {

    List<LanguageResponse> addLanguage(
            Long resumeId,
            Long candidateId,
            List<LanguageRequest> request
    );

    List<LanguageResponse> getResumeLanguages(
            Long resumeId,
            Long candidateId
    );

    LanguageResponse getLanguageById(
            Long languageId,
            Long candidateId
    );

    LanguageResponse updateLanguage(
            Long languageId,
            Long candidateId,
            LanguageUpdateRequest request
    );

    void deleteLanguage(
            Long languageId,
            Long candidateId
    );
}