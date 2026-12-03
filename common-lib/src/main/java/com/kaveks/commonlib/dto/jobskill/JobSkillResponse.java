package com.kaveks.commonlib.dto.jobskill;

import com.kaveks.commonlib.domain.job.SkillCategory;

import java.time.LocalDateTime;

public record JobSkillResponse(
        Long id,
        String name,
        String slug,
        SkillCategory category,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}