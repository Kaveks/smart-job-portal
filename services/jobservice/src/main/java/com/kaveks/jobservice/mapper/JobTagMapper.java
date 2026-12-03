
package com.kaveks.jobservice.mapper;

import com.kaveks.commonlib.dto.jobtag.JobTagRequest;
import com.kaveks.commonlib.dto.jobtag.JobTagResponse;
import com.kaveks.commonlib.dto.jobtag.JobTagUpdateRequest;
import com.kaveks.jobservice.model.JobTag;
import org.springframework.stereotype.Component;

@Component
public class JobTagMapper {

    public JobTag toEntity(JobTagRequest request) {
        return JobTag.builder()
                .name(normalizeName(request.name()))
                .active(true)
                .build();
    }

    public void updateEntity(
            JobTagUpdateRequest request,
            JobTag tag
    ) {
        if (request.name() != null) {
            tag.setName(normalizeName(request.name()));
        }
    }

    public JobTagResponse toResponse(JobTag tag) {
        return new JobTagResponse(
                tag.getId(),
                tag.getName(),
                tag.getSlug(),
                tag.isActive(),
                tag.getCreatedAt(),
                tag.getUpdatedAt()
        );
    }

    private String normalizeName(String name) {
        return name.trim().replaceAll("\\s+", " ");
    }
}
