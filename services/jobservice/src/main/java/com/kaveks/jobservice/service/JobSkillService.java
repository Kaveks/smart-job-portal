package com.kaveks.jobservice.service;

import com.kaveks.commonlib.domain.job.SkillCategory;
import com.kaveks.commonlib.dto.jobskill.JobSkillActivationRequest;
import com.kaveks.commonlib.dto.jobskill.JobSkillRequest;
import com.kaveks.commonlib.dto.jobskill.JobSkillResponse;
import com.kaveks.commonlib.dto.jobskill.JobSkillUpdateRequest;

import java.util.List;

public interface JobSkillService {

    List<JobSkillResponse> getAllSkills();

    List<JobSkillResponse> getActiveSkills();

    List<JobSkillResponse> getSkillsByCategory(SkillCategory category);

    JobSkillResponse getSkillById(Long skillId);

    JobSkillResponse createSkill(JobSkillRequest request);

    JobSkillResponse updateSkill(
            Long skillId,
            JobSkillUpdateRequest request
    );

    JobSkillResponse updateSkillActivation(
            Long skillId,
            JobSkillActivationRequest request
    );
}
