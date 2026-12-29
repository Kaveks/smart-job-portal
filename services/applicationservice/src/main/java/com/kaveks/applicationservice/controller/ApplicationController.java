
package com.kaveks.applicationservice.controller;

import com.kaveks.applicationservice.payload.ApplicationRequest;
import com.kaveks.applicationservice.payload.ApplicationWithdraw;
import com.kaveks.applicationservice.payload.CompanyApplicationFilterRequest;
import com.kaveks.applicationservice.service.ApplicationService;
import com.kaveks.commonlib.domain.jobapplication.AiShortlistStatus;
import com.kaveks.commonlib.domain.jobapplication.ApplicationStatus;
import com.kaveks.commonlib.domain.user.UserRole;
import com.kaveks.commonlib.dto.jobapplication.ApplicationResponse;
import com.kaveks.commonweb.security.annotation.AllowedRoles;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;


    /**
     * Submit a job application.
     */
    @PostMapping
    @AllowedRoles({UserRole.ROLE_JOB_SEEKER})
    public ResponseEntity<ApplicationResponse> createApplication(
            @Valid @RequestBody ApplicationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        ApplicationResponse response =
                applicationService.createApplication(jwt, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get an application by ID.
     * Accessible to its candidate or employer.
     */
    @GetMapping("/{applicationId}")
    @AllowedRoles({UserRole.ROLE_EMPLOYER, UserRole.ROLE_JOB_SEEKER})
    public ResponseEntity<ApplicationResponse> getApplicationById(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationById(applicationId, jwt)
        );
    }

    /**
     * Get applications belonging to the authenticated candidate.
     */
    @GetMapping("/my")
    @AllowedRoles({UserRole.ROLE_JOB_SEEKER})
    public ResponseEntity<Page<ApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {


        return ResponseEntity.ok(
                applicationService.getMyApplications(jwt, pageable)
        );
    }

    /**
     * Get applications submitted for a particular job.
     */
    @GetMapping("/jobs/{jobId}")
    @AllowedRoles({UserRole.ROLE_EMPLOYER})
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsForJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ){

        return ResponseEntity.ok(
                applicationService.getApplicationsForJob(
                        jobId,
                        jwt,
                        pageable
                )
        );
    }
    /**
     * Get applications submitted to companies owned by the authenticated employer.
     */
    @GetMapping("/companies")
    @AllowedRoles({UserRole.ROLE_EMPLOYER})
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsForCompany(
            @ModelAttribute CompanyApplicationFilterRequest filters,
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationsForCompany(
                        jwt,
                        filters,
                        pageable
                )
        );
    }


    /**
     * Update a candidate's pending application.
     */
    @PutMapping("/{applicationId}")
    @AllowedRoles({UserRole.ROLE_JOB_SEEKER})
    public ResponseEntity<ApplicationResponse> updateApplication(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ApplicationRequest request
    ) {
        return ResponseEntity.ok(
                applicationService.updateApplication(applicationId, jwt, request)
        );
    }

    /**
     * Update an application's status.
     */
    @PatchMapping("/{applicationId}/status")
    @AllowedRoles({UserRole.ROLE_EMPLOYER})
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam ApplicationStatus status,
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(
                        applicationId,
                        jwt,
                        status
                )
        );
    }

    /**
     * Delete a pending application.
     */
    @DeleteMapping("/{applicationId}")
    @AllowedRoles({UserRole.ROLE_JOB_SEEKER})
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt
    ) {


        applicationService.deleteApplication(applicationId, jwt);

        return ResponseEntity.noContent().build();
    }

    /**
     * Withdraw an application.
     */
    @PatchMapping("/{applicationId}/withdraw")
    @AllowedRoles({UserRole.ROLE_JOB_SEEKER})
    public ResponseEntity<ApplicationResponse> withdrawApplication(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody(required = false) ApplicationWithdraw withdrawnReason
    ) {

        return ResponseEntity.ok(
                applicationService.withdrawApplication(
                        applicationId,
                        jwt,
                        withdrawnReason
                )
        );
    }

    /**
     * Toggle whether an application is starred by the employer.
     */
    @PatchMapping("/{applicationId}/star")
    @AllowedRoles({UserRole.ROLE_EMPLOYER})
    public ResponseEntity<ApplicationResponse> toggleStar(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                applicationService.toggleStar(applicationId, jwt)
        );
    }
}
