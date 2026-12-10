package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.EducationResponse;
import com.kaveks.commonlib.dto.resume.EducationUpdateRequest;
import com.kaveks.resumeservice.model.Education;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.commonlib.dto.resume.EducationRequest;
import org.springframework.stereotype.Component;

@Component
public class EducationMapper {

    public Education toEntity(
            EducationRequest request,
            Resume resume
    ) {
        return Education.builder()
                .institution(request.getInstitution().trim())
                .level(request.getLevel())
                .qualification(request.getQualification().trim())
                .fieldOfStudy(trimToNull(request.getFieldOfStudy()))
                .grade(trimToNull(request.getGrade()))
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isCurrent(Boolean.TRUE.equals(request.getIsCurrent()))
                .description(trimToNull(request.getDescription()))
                .displayOrder(
                        request.getDisplayOrder() != null
                                ? request.getDisplayOrder()
                                : 0
                )
                .resume(resume)
                .build();
    }

    public void updateEducation(
            Education education,
            EducationUpdateRequest request
    ) {
        if (request.getInstitution() != null) {
            education.setInstitution(request.getInstitution().trim());
        }

        if (request.getLevel() != null) {
            education.setLevel(request.getLevel());
        }

        if (request.getQualification() != null) {
            education.setQualification(request.getQualification().trim());
        }

        if (request.getFieldOfStudy() != null) {
            education.setFieldOfStudy(
                    trimToNull(request.getFieldOfStudy())
            );
        }

        if (request.getGrade() != null) {
            education.setGrade(trimToNull(request.getGrade()));
        }

        if (request.getStartDate() != null) {
            education.setStartDate(request.getStartDate());
        }

        if (request.getEndDate() != null) {
            education.setEndDate(request.getEndDate());
        }

        if (request.getIsCurrent() != null) {
            education.setIsCurrent(request.getIsCurrent());

            // An ongoing education record cannot have an end date.
            if (Boolean.TRUE.equals(request.getIsCurrent())) {
                education.setEndDate(null);
            }
        }

        if (request.getDescription() != null) {
            education.setDescription(
                    trimToNull(request.getDescription())
            );
        }

        if (request.getDisplayOrder() != null) {
            education.setDisplayOrder(request.getDisplayOrder());
        }
    }

    public EducationResponse toResponse(Education education) {
        return EducationResponse.builder()
                .id(education.getId())
                .institution(education.getInstitution())
                .level(education.getLevel())
                .qualification(education.getQualification())
                .fieldOfStudy(education.getFieldOfStudy())
                .grade(education.getGrade())
                .startDate(education.getStartDate())
                .endDate(education.getEndDate())
                .isCurrent(education.getIsCurrent())
                .description(education.getDescription())
                .displayOrder(education.getDisplayOrder())
                .createdAt(education.getCreatedAt())
                .updatedAt(education.getUpdatedAt())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}