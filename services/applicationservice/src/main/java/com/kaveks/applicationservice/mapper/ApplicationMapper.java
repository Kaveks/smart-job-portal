package com.kaveks.applicationservice.mapper;

import com.kaveks.applicationservice.model.Application;
import com.kaveks.applicationservice.payload.ApplicationRequest;
import com.kaveks.commonlib.dto.company.CompanyResponse;
import com.kaveks.commonlib.dto.job.JobResponse;
import com.kaveks.commonlib.dto.jobapplication.ApplicationResponse;
import com.kaveks.commonlib.dto.user.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public Application toEntity(
            ApplicationRequest request,
            Long candidateId,
            Long companyId,
            Long employerId
    ) {
        if (request == null) {
            return null;
        }

        return Application.builder()
                .candidateId(candidateId)
                .jobId(request.getJobId())
                .companyId(companyId)
                .employerId(employerId)
                .resumeId(request.getResumeId())
                .coverLetter(request.getCoverLetter())
                .expectedSalary(request.getExpectedSalary())
                .availableFrom(request.getAvailableFrom())
                .build();
    }

    public Application updateEntity(
            Application existing,
            ApplicationRequest request
    ) {
        if (existing == null || request == null) {
            return existing;
        }

        if (request.getResumeId() != null) {
            existing.setResumeId(request.getResumeId());
        }

        if (request.getCoverLetter() != null) {
            existing.setCoverLetter(request.getCoverLetter());
        }

        if (request.getExpectedSalary() != null) {
            existing.setExpectedSalary(request.getExpectedSalary());
        }

        if (request.getAvailableFrom() != null) {
            existing.setAvailableFrom(request.getAvailableFrom());
        }

        return existing;
    }

    public ApplicationResponse toResponse(
            Application application,
            UserResponse candidate,
            JobResponse job,
            CompanyResponse company
    ) {
        if (application == null) {
            return null;
        }

        return ApplicationResponse.builder()
                .id(application.getId())
                .candidate(candidate)
                .job(job)
                .company(company)
                .employerId(application.getEmployerId())
                .resumeId(application.getResumeId())
                .coverLetter(application.getCoverLetter())
                .status(application.getStatus())
                .expectedSalary(application.getExpectedSalary())
                .availableFrom(application.getAvailableFrom())
                .isStarred(application.getIsStarred())
                .withdrawnAt(application.getWithdrawnAt())
                .withdrawnReason(application.getWithdrawnReason())
                .appliedAt(application.getAppliedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}