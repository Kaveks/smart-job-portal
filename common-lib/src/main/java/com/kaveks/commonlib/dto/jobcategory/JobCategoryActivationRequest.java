package com.kaveks.commonlib.dto.jobcategory;

import jakarta.validation.constraints.NotNull;

public record JobCategoryActivationRequest(
        @NotNull(message = "Active status is required")
        Boolean active
) {}
