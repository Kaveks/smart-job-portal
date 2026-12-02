package com.kaveks.commonlib.dto.jobcategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobCategoryRequest(

        @NotBlank(message = "Category name is required")
        @Size(max = 150, message = "Category name cannot exceed 150 characters")
        String name,

        String description,

        String iconUrl,

        Long parentId

) {}