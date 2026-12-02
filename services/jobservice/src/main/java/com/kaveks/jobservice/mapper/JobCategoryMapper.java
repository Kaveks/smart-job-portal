package com.kaveks.jobservice.mapper;

import com.kaveks.commonlib.dto.jobcategory.JobCategoryRequest;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryResponse;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryUpdateRequest;
import com.kaveks.jobservice.model.JobCategory;
import org.springframework.stereotype.Component;

@Component
public class JobCategoryMapper {
    public JobCategory toEntity(JobCategoryRequest request) {

        JobCategory category = new JobCategory();

        category.setName(request.name().trim());
        category.setDescription(request.description());
        category.setIconUrl(request.iconUrl());
        category.setActive(true);

        return category;
    }
    public void updateEntity(
            JobCategoryUpdateRequest request,
            JobCategory category
    ) {

        if (request.name() != null) {
            category.setName(request.name().trim());
        }

        if (request.description() != null) {
            category.setDescription(request.description());
        }

        if (request.iconUrl() != null) {
            category.setIconUrl(request.iconUrl());
        }
    }

    public JobCategoryResponse toResponse(JobCategory category) {

        return new JobCategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getIconUrl(),
                category.getParent() != null
                        ? category.getParent().getId()
                        : null,
                category.getParent() != null
                        ? category.getParent().getName()
                        : null,
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
