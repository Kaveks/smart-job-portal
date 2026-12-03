package com.kaveks.commonlib.dto.jobskill;

import jakarta.validation.constraints.NotNull;

public record JobSkillActivationRequest(

        @NotNull
        Boolean active
) {
}