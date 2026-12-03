package com.kaveks.commonlib.dto.jobskill;

import com.kaveks.commonlib.domain.job.SkillCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JobSkillRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        SkillCategory category
) {
}