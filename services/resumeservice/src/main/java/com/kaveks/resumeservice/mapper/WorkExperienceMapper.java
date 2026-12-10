
package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.WorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.UpdateWorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.WorkExperienceResponse;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.model.WorkExperience;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class WorkExperienceMapper {

    public WorkExperience toEntity(
            WorkExperienceRequest request,
            Resume resume
    ) {

        boolean isCurrent = Boolean.TRUE.equals(request.getIsCurrent());

        return WorkExperience.builder()
                .resume(resume)
                .companyName(request.getCompanyName())
                .jobTitle(request.getJobTitle())
                .employmentType(request.getEmploymentType())
                .location(request.getLocation())
                .startDate(request.getStartDate())
                .endDate(isCurrent ? null : request.getEndDate())
                .isCurrent(isCurrent)
                .description(request.getDescription())
                .technologies(request.getTechnologies() != null
                        ? new ArrayList<>(request.getTechnologies())
                        : new ArrayList<>())
                .displayOrder(request.getDisplayOrder() != null
                        ? request.getDisplayOrder()
                        : 0)
                .build();
    }

    public void updateWorkExperience(
            WorkExperience workExperience,
            UpdateWorkExperienceRequest request
    ) {

        if (request.getCompanyName() != null) {
            workExperience.setCompanyName(request.getCompanyName());
        }

        if (request.getJobTitle() != null) {
            workExperience.setJobTitle(request.getJobTitle());
        }

        if (request.getEmploymentType() != null) {
            workExperience.setEmploymentType(request.getEmploymentType());
        }

        if (request.getLocation() != null) {
            workExperience.setLocation(request.getLocation());
        }

        if (request.getStartDate() != null) {
            workExperience.setStartDate(request.getStartDate());
        }

        if (Boolean.TRUE.equals(request.getIsCurrent())) {
            workExperience.setIsCurrent(true);
            workExperience.setEndDate(null);

        } else {

            if (request.getIsCurrent() != null) {
                workExperience.setIsCurrent(false);
            }

            if (request.getEndDate() != null) {
                workExperience.setEndDate(request.getEndDate());
            }
        }

        if (request.getDescription() != null) {
            workExperience.setDescription(request.getDescription());
        }

        if (request.getTechnologies() != null) {
            workExperience.setTechnologies(
                    new ArrayList<>(request.getTechnologies())
            );
        }

        if (request.getDisplayOrder() != null) {
            workExperience.setDisplayOrder(request.getDisplayOrder());
        }
    }

    public WorkExperienceResponse toResponse(
            WorkExperience workExperience
    ) {

        return WorkExperienceResponse.builder()
                .id(workExperience.getId())
                .resumeId(workExperience.getResume().getId())
                .companyName(workExperience.getCompanyName())
                .jobTitle(workExperience.getJobTitle())
                .employmentType(workExperience.getEmploymentType())
                .location(workExperience.getLocation())
                .startDate(workExperience.getStartDate())
                .endDate(workExperience.getEndDate())
                .isCurrent(workExperience.getIsCurrent())
                .description(workExperience.getDescription())
                .technologies(workExperience.getTechnologies() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(workExperience.getTechnologies()))
                .displayOrder(workExperience.getDisplayOrder())
                .createdAt(workExperience.getCreatedAt())
                .updatedAt(workExperience.getUpdatedAt())
                .build();
    }
}
