package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.ResumeSkillRequest;
import com.kaveks.commonlib.dto.resume.ResumeSkillResponse;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.model.ResumeSkill;
import com.kaveks.resumeservice.payload.ResumeSkillUpdateRequest;
import org.springframework.stereotype.Component;

@Component
public class ResumeSkillMapper {

    public ResumeSkill toEntity(
            ResumeSkillRequest request,
            Resume resume
    ) {
        return ResumeSkill.builder()
                .name(request.getName().trim())
                .proficiency(request.getProficiency())
                .yearsOfExperience(request.getYearsOfExperience())
                .displayOrder(
                        request.getDisplayOrder() != null
                                ? request.getDisplayOrder()
                                : 0
                )
                .resume(resume)
                .build();
    }

    public void updateSkill(
            ResumeSkill skill,
            ResumeSkillUpdateRequest request
    ) {
        if (request.getName() != null) {
            skill.setName(request.getName().trim());
        }

        if (request.getProficiency() != null) {
            skill.setProficiency(request.getProficiency());
        }

        if (request.getYearsOfExperience() != null) {
            skill.setYearsOfExperience(request.getYearsOfExperience());
        }

        if (request.getDisplayOrder() != null) {
            skill.setDisplayOrder(request.getDisplayOrder());
        }
    }

    public ResumeSkillResponse toResponse(ResumeSkill skill) {
        return ResumeSkillResponse.builder()
                .id(skill.getId())
                .name(skill.getName())
                .proficiency(skill.getProficiency())
                .yearsOfExperience(skill.getYearsOfExperience())
                .displayOrder(skill.getDisplayOrder())
                .createdAt(skill.getCreatedAt())
                .updatedAt(skill.getUpdatedAt())
                .build();
    }
}