package com.kaveks.jobservice.mapper;


import com.kaveks.commonlib.dto.jobskill.JobSkillRequest;
import com.kaveks.commonlib.dto.jobskill.JobSkillResponse;
import com.kaveks.commonlib.dto.jobskill.JobSkillUpdateRequest;
import com.kaveks.jobservice.model.JobSkill;
import org.springframework.stereotype.Component;

@Component
public class JobSkillMapper {

    public JobSkill toEntity(JobSkillRequest request) {
        return JobSkill.builder()
                .name(request.name().trim())
                .category(request.category())
                .active(true)
                .build();
    }

    public void updateEntity(
            JobSkillUpdateRequest request,
            JobSkill skill
    ) {
        if (request.name() != null) {
            skill.setName(request.name().trim());
        }

        if (request.category() != null) {
            skill.setCategory(request.category());
        }
    }

    public JobSkillResponse toResponse(JobSkill skill) {
        return new JobSkillResponse(
                skill.getId(),
                skill.getName(),
                skill.getSlug(),
                skill.getCategory(),
                skill.isActive(),
                skill.getCreatedAt(),
                skill.getUpdatedAt()
        );
    }
}
