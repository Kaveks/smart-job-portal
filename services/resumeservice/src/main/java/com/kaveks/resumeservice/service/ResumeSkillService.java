package com.kaveks.resumeservice.service;
import com.kaveks.commonlib.dto.resume.ResumeSkillRequest;
import com.kaveks.commonlib.dto.resume.ResumeSkillResponse;
import com.kaveks.resumeservice.payload.ResumeSkillUpdateRequest;

import java.util.List;

public interface ResumeSkillService {

    List<ResumeSkillResponse> addSkills(
            Long resumeId,
            Long candidateId,
            List<ResumeSkillRequest> requests
    );

    List<ResumeSkillResponse> getResumeSkills(
            Long resumeId,
            Long candidateId
    );

    ResumeSkillResponse getSkillById(
            Long skillId,
            Long candidateId
    );

    ResumeSkillResponse updateSkill(
            Long skillId,
            Long candidateId,
            ResumeSkillUpdateRequest request
    );

    void deleteSkill(
            Long skillId,
            Long candidateId
    );
}