package com.kaveks.commonlib.dto.jobskill;

import com.kaveks.commonlib.domain.job.SkillCategory;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record JobSkillUpdateRequest(

        @Size(max = 100)
        @Pattern(
                regexp = ".*\\S.*",
                message = "Skill name cannot be blank"
        )
        String name,

        SkillCategory category
) {
}