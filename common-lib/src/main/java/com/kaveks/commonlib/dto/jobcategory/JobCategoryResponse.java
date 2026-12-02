package com.kaveks.commonlib.dto.jobcategory;

import java.time.LocalDateTime;

public record JobCategoryResponse(
        Long id,
        String name,
        String slug,
        String description,
        String iconUrl,
        Long parentId,
        String parentName,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}