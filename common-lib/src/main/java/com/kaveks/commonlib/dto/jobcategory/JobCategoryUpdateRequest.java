
package com.kaveks.commonlib.dto.jobcategory;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record JobCategoryUpdateRequest(

        @Pattern(
                regexp = ".*\\S.*",
                message = "Category name cannot be blank"
        )
        @Size(max = 150, message = "Category name cannot exceed 150 characters")
        String name,

        String description,

        @Size(max = 2048, message = "Icon URL cannot exceed 2048 characters")
        String iconUrl,

        Long parentId
) {
}