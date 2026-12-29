package com.kaveks.applicationservice.service;

import com.kaveks.applicationservice.payload.ApplicationRequest;
import com.kaveks.applicationservice.payload.ApplicationWithdraw;
import com.kaveks.applicationservice.payload.CompanyApplicationFilterRequest;
import com.kaveks.commonlib.domain.jobapplication.ApplicationStatus;
import com.kaveks.commonlib.dto.jobapplication.ApplicationResponse;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationService {
    ApplicationResponse createApplication(
            Jwt jwt,
            ApplicationRequest request
    );
    ApplicationResponse getApplicationById(
            Long applicationId,
            Jwt jwt
    );

    Page<ApplicationResponse> getMyApplications(Jwt jwt,Pageable pageable);

    Page<ApplicationResponse> getApplicationsForJob(
            Long jobId,
            Jwt jwt,
            Pageable pageable
    );
    Page<ApplicationResponse> getApplicationsForCompany(
            Jwt jwt,
            CompanyApplicationFilterRequest filters,
            Pageable pageable
    );
    ApplicationResponse updateApplication(
            Long applicationId,
            Jwt jwt,
            ApplicationRequest request
    );

    ApplicationResponse updateApplicationStatus(
            Long applicationId,
            Jwt jwt,
            ApplicationStatus status
    );

    void deleteApplication(
            Long applicationId,
            Jwt jwt
    );

    ApplicationResponse withdrawApplication(
            Long applicationId,
            Jwt jwt,
            ApplicationWithdraw withdrawnReason
    );

    ApplicationResponse toggleStar(
            Long applicationId,
            Jwt jwt
    );


}
