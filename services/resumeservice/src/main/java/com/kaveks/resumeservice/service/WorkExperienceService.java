
package com.kaveks.resumeservice.service;

import com.kaveks.commonlib.dto.resume.UpdateWorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.WorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.WorkExperienceResponse;

import java.util.List;

public interface WorkExperienceService {

    List<WorkExperienceResponse> addWorkExperience(
            Long resumeId,
            Long candidateId,
            List<WorkExperienceRequest> requests
    );

    List<WorkExperienceResponse> getWorkExperiences(
            Long resumeId,
            Long candidateId
    );
    WorkExperienceResponse getWorkExperience(
            Long workExperienceId,
            Long candidateId
    );

    WorkExperienceResponse updateWorkExperience(
            Long workExperienceId,
            Long candidateId,
            UpdateWorkExperienceRequest request
    );

    void deleteWorkExperience(
            Long workExperienceId,
            Long candidateId
    );
}
