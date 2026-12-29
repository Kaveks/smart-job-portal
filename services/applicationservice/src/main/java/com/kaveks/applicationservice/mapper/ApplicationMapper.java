package com.kaveks.applicationservice.mapper;

import com.kaveks.applicationservice.model.Application;
import com.kaveks.applicationservice.model.ApplicationNote;
import com.kaveks.applicationservice.payload.ApplicationRequest;
import com.kaveks.commonlib.dto.company.CompanyResponse;
import com.kaveks.commonlib.dto.job.JobResponse;
import com.kaveks.commonlib.dto.jobapplication.ApplicationNoteResponse;
import com.kaveks.commonlib.dto.jobapplication.ApplicationResponse;
import com.kaveks.commonlib.dto.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ApplicationMapper {

    private final ApplicationNoteMapper applicationNoteMapper;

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

    public void updateEntity(
            Application existing,
            ApplicationRequest request
    ) {
        if (existing == null || request == null) {
            return;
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
    }

    public ApplicationResponse toResponse(
            Application application,
            UserResponse candidate,
            JobResponse job,
            CompanyResponse company,
            List<ApplicationNote> notes
    ) {
        if (application == null) {
            return null;
        }

        List<ApplicationNoteResponse> noteResponses = notes == null
                ? List.of()
                : notes.stream()
                .map(applicationNoteMapper::toResponse)
                .toList();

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
                .notes(noteResponses)
                .withdrawnAt(application.getWithdrawnAt())
                .withdrawnReason(application.getWithdrawnReason())
                .appliedAt(application.getAppliedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}