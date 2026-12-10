package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.ProjectRequest;
import com.kaveks.commonlib.dto.resume.ProjectResponse;
import com.kaveks.commonlib.dto.resume.ProjectUpdateRequest;
import com.kaveks.resumeservice.model.Project;
import com.kaveks.resumeservice.model.Resume;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ProjectMapper {

    public Project toEntity(
            ProjectRequest request,
            Resume resume
    ) {
        return Project.builder()
                .title(request.getTitle().trim())
                .description(trimToNull(request.getDescription()))
                .technologies(normalizeTechnologies(request.getTechnologies()))
                .projectUrl(trimToNull(request.getProjectUrl()))
                .sourceUrl(trimToNull(request.getSourceUrl()))
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isOngoing(Boolean.TRUE.equals(request.getIsOngoing()))
                .displayOrder(
                        request.getDisplayOrder() != null
                                ? request.getDisplayOrder()
                                : 0
                )
                .resume(resume)
                .build();
    }

    public void updateProject(
            Project project,
            ProjectUpdateRequest request
    ) {
        if (request.getTitle() != null) {
            project.setTitle(request.getTitle().trim());
        }

        if (request.getDescription() != null) {
            project.setDescription(trimToNull(request.getDescription()));
        }

        if (request.getTechnologies() != null) {
            project.setTechnologies(
                    normalizeTechnologies(request.getTechnologies())
            );
        }

        if (request.getProjectUrl() != null) {
            project.setProjectUrl(trimToNull(request.getProjectUrl()));
        }

        if (request.getSourceUrl() != null) {
            project.setSourceUrl(trimToNull(request.getSourceUrl()));
        }

        if (request.getStartDate() != null) {
            project.setStartDate(request.getStartDate());
        }

        if (request.getEndDate() != null) {
            project.setEndDate(request.getEndDate());
        }

        if (request.getIsOngoing() != null) {
            project.setIsOngoing(request.getIsOngoing());

            if (Boolean.TRUE.equals(request.getIsOngoing())) {
                project.setEndDate(null);
            }
        }

        if (request.getDisplayOrder() != null) {
            project.setDisplayOrder(request.getDisplayOrder());
        }
    }

    public ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getTechnologies() != null
                        ? List.copyOf(project.getTechnologies())
                        : List.of(),
                project.getProjectUrl(),
                project.getSourceUrl(),
                project.getStartDate(),
                project.getEndDate(),
                project.getIsOngoing(),
                project.getDisplayOrder(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    private List<String> normalizeTechnologies(List<String> technologies) {
        if (technologies == null) {
            return new ArrayList<>();
        }

        return technologies.stream()
                .map(String::trim)
                .filter(technology -> !technology.isBlank())
                .distinct()
                .toList();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}