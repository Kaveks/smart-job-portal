package com.kaveks.resumeservice.service;

import com.kaveks.commonlib.dto.resume.EducationRequest;
import com.kaveks.commonlib.dto.resume.EducationResponse;
import com.kaveks.commonlib.dto.resume.EducationUpdateRequest;

import java.util.List;

public interface EducationService {

    List<EducationResponse> addEducation(
            Long resumeId,
            Long candidateId,
            List<EducationRequest> requests
    );

    List<EducationResponse> getResumeEducation(
            Long resumeId,
            Long candidateId
    );

    EducationResponse getEducationById(
            Long educationId,
            Long candidateId
    );

    EducationResponse updateEducation(
            Long educationId,
            Long candidateId,
            EducationUpdateRequest request
    );

    void deleteEducation(
            Long educationId,
            Long candidateId
    );
}