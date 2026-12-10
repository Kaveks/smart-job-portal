package com.kaveks.resumeservice.service;

import com.kaveks.commonlib.dto.resume.PersonalInfoUpdate;
import com.kaveks.commonlib.dto.resume.ResumeResponse;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.payload.CreateResumeRequest;

import java.util.List;

public interface ResumeService {

    ResumeResponse createResume(CreateResumeRequest request, Long candidateId);

    ResumeResponse getResumeById(Long resumeId, Long candidateId);

    List<ResumeResponse> getMyResumes(Long candidateId);

    ResumeResponse updatePersonalInfo(
            Long resumeId,
            Long candidateId,
            PersonalInfoUpdate request
    );

    ResumeResponse updateSummary(Long resumeId, Long candidateId, String summary);

    ResumeResponse setDefault(Long resumeId, Long candidateId);

    void deleteResume(Long resumeId, Long candidateId);

    // Internal usage
//    Resume getResumeEntity(Long resumeId);
}