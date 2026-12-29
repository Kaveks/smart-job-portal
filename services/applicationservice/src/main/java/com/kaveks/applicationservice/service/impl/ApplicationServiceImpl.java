package com.kaveks.applicationservice.service.impl;

import com.kaveks.applicationservice.client.CompanyServiceClient;
import com.kaveks.applicationservice.client.JobServiceClient;
import com.kaveks.applicationservice.client.ResumeServiceClient;
import com.kaveks.applicationservice.client.UserServiceClient;
import com.kaveks.applicationservice.mapper.ApplicationMapper;
import com.kaveks.applicationservice.model.Application;
import com.kaveks.applicationservice.model.ApplicationNote;
import com.kaveks.applicationservice.payload.ApplicationRequest;
import com.kaveks.applicationservice.payload.ApplicationWithdraw;
import com.kaveks.applicationservice.payload.CompanyApplicationFilterRequest;
import com.kaveks.applicationservice.repository.ApplicationNoteRepository;
import com.kaveks.applicationservice.repository.ApplicationRepository;
import com.kaveks.applicationservice.service.ApplicationService;
import com.kaveks.applicationservice.specification.ApplicationSpecification;
import com.kaveks.commonlib.domain.jobapplication.ApplicationStatus;
import com.kaveks.commonlib.domain.user.UserRole;
import com.kaveks.commonlib.dto.job.JobResponse;
import com.kaveks.commonlib.dto.jobapplication.ApplicationResponse;
import com.kaveks.commonlib.dto.resume.ResumeResponse;
import com.kaveks.commonlib.dto.user.UserResponse;
import com.kaveks.commonlib.dto.company.CompanyResponse;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final ApplicationMapper applicationMapper;

    private final JobServiceClient jobServiceClient;
    private final CompanyServiceClient companyServiceClient;
    private final UserServiceClient userServiceClient;
    private final ResumeServiceClient resumeServiceClient;
    private final ApplicationNoteRepository applicationNoteRepository;

    private final JwtRequestExtractor jwtRequestExtractor;
    @Override
    public ApplicationResponse createApplication(Jwt jwt, ApplicationRequest request) {

        Long candidateId = jwtRequestExtractor.extractUserId(jwt);


        // candidate verification
        UserResponse candidate = userServiceClient.getUserById(jwt);

        if (candidate == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Candidate not found"
            );
        }

        // job verification
        JobResponse job = jobServiceClient.getJobById(request.getJobId(),jwt);

        if (job == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Job not found"
            );
        }

        // company verification
        CompanyResponse company =
                companyServiceClient.getCompanyById(job.getCompanyId(),jwt);

        if (company == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Company  associated with this job not found"
            );
        }

        // resume verifications
        ResumeResponse resume = resumeServiceClient.getResumeById(
                request.getResumeId(),
                jwt
        );

        if (resume == null || !candidateId.equals(resume.getCandidateId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "The selected resume does not belong to this candidate"
            );
        }

        // check if job already applied
        if (applicationRepository.existsByCandidateIdAndJobIdAndStatusNot(
                candidateId,
                job.getId(),
                ApplicationStatus.WITHDRAWN
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied for this job"
            );
        }

        Application application = applicationMapper.toEntity(
                request,
                candidateId,
                company.getId(),
                company.getOwnerId()
        );

        Application savedApplication = applicationRepository.save(application);
        // TODO : Implement Ai screening on a background thread

        return applicationMapper.toResponse(
                savedApplication,
                candidate,
                job,
                company,
                List.of()

        );
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(
            Long applicationId,
            Jwt jwt
    ) {
        Long userId = jwtRequestExtractor.extractUserId(jwt);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        List<String> roles = jwt.getClaimAsStringList("roles");

        if (roles == null || roles.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User role could not be determined"
            );
        }

        // Job seeker: can only access their own applications.
        if (roles.contains(UserRole.ROLE_JOB_SEEKER.name())) {

            if (!application.getCandidateId().equals(userId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not authorized to view this application"
                );
            }

            // Employer: can only access applications submitted to their companies.
        } else if (roles.contains(UserRole.ROLE_EMPLOYER.name())) {

            CompanyResponse company =
                    companyServiceClient.getCompanyById(
                            application.getCompanyId(),
                            jwt
                    );

            verifyEmployerOwnership(company, userId);

        } else {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to view applications"
            );
        }

        return buildApplicationResponse(application, jwt);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getMyApplications(
            Jwt jwt,
            Pageable pageable
    ) {
        Long candidateId=jwtRequestExtractor.extractUserId(jwt);
        return applicationRepository
                .findByCandidateIdOrderByAppliedAtDesc(candidateId, pageable)
                .map(application -> buildApplicationResponse(application, jwt));
    }


    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getApplicationsForJob(
            Long jobId,
            Jwt jwt,
            Pageable pageable
    ) {
        Long employerId= jwtRequestExtractor.extractUserId(jwt);
        JobResponse job = jobServiceClient.getJobById(jobId,jwt);

        if (job == null || job.getCompanyId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Job not found"
            );
        }

        CompanyResponse company =
                companyServiceClient.getCompanyById(job.getCompanyId(),jwt);

        verifyEmployerOwnership(company, employerId);

        return applicationRepository
                .findByJobIdOrderByAppliedAtDesc(jobId, pageable)
                .map(application -> buildApplicationResponse(application, jwt));
    }


    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getApplicationsForCompany(
            Jwt jwt,
            CompanyApplicationFilterRequest filters,
            Pageable pageable
    ) {
        List<CompanyResponse> companies =
                companyServiceClient.getMyCompanies(jwt);

        List<Long> companyIds = companies.stream()
                .map(CompanyResponse::getId)
                .toList();

        Pageable effectivePageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                getApplicationSort(filters.getSortBy())
        );

        if (companyIds.isEmpty()) {
            return Page.empty(effectivePageable);
        }

        return applicationRepository.findAll(
                        ApplicationSpecification.filterApplications(
                                companyIds,
                                filters
                        ),
                        effectivePageable
                )
                .map(application -> buildApplicationResponse(application, jwt));
    }


    @Override
    public ApplicationResponse updateApplication(Long applicationId, Jwt jwt, ApplicationRequest request) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        Application application = applicationRepository
                .findByIdAndCandidateId(applicationId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending applications can be updated"
            );
        }

        if (request.getResumeId() != null) {
            ResumeResponse resume = resumeServiceClient.getResumeById(
                    request.getResumeId(),
                    jwt
            );

            if (resume == null || !candidateId.equals(resume.getCandidateId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "The selected resume does not belong to this candidate"
                );
            }
        }

        applicationMapper.updateEntity(application, request);

        Application updatedApplication =
                applicationRepository.save(application);

        return buildApplicationResponse(updatedApplication,jwt);
    }


    @Override
    public ApplicationResponse updateApplicationStatus(Long applicationId, Jwt jwt, ApplicationStatus status) {
        Long employerId=jwtRequestExtractor.extractUserId(jwt);
        Application application = applicationRepository
                .findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application status is required"
            );
        }

        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A withdrawn application cannot be updated"
            );
        }

        application.setStatus(status);

        Application updatedApplication =
                applicationRepository.save(application);

        return buildApplicationResponse(updatedApplication,jwt);
    }

    @Override
    public void deleteApplication(Long applicationId, Jwt jwt) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);
        Application application = applicationRepository
                .findByIdAndCandidateId(applicationId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending applications can be deleted"
            );
        }

        applicationRepository.delete(application);
    }

    @Override
    public ApplicationResponse withdrawApplication(
            Long applicationId,
            Jwt jwt,
            ApplicationWithdraw withdrawnReason
    ) {
        Long candidateId=jwtRequestExtractor.extractUserId(jwt);
        Application application = applicationRepository
                .findByIdAndCandidateId(applicationId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Application has already been withdrawn"
            );
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);
        application.setWithdrawnAt(LocalDateTime.now());
        application.setWithdrawnReason(
                withdrawnReason == null ? null : withdrawnReason.getReason()
        );

        Application updatedApplication =
                applicationRepository.save(application);

        return buildApplicationResponse(updatedApplication,jwt);
    }

    @Override
    public ApplicationResponse toggleStar(
            Long applicationId,
            Jwt jwt
    ) {
        Long employerId=jwtRequestExtractor.extractUserId(jwt);
        Application application = applicationRepository
                .findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        application.setIsStarred(!Boolean.TRUE.equals(application.getIsStarred()));

        Application updatedApplication =
                applicationRepository.save(application);

        return buildApplicationResponse(updatedApplication,jwt);
    }

    private void verifyEmployerOwnership(
            CompanyResponse company,
            Long employerId
    ) {
        if (company == null || company.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Company not found"
            );
        }

        if (!company.getOwnerId().equals(employerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to manage this company's applications"
            );
        }
    }

    private ApplicationResponse buildApplicationResponse(
            Application application,
            Jwt jwt
    ) {
        UserResponse candidate =
                userServiceClient.getUserById(jwt);

        JobResponse job =
                jobServiceClient.getJobById(application.getJobId(),jwt);

        CompanyResponse company =
                companyServiceClient.getCompanyById(application.getCompanyId(),jwt);

        List<ApplicationNote> notes =getNotes(application.getId());
        return applicationMapper.toResponse(
                application,
                candidate,
                job,
                company,
                notes
        );
    }

    private Sort getApplicationSort(String sortBy) {

        // Default sorting: newest applications first.
        if (sortBy == null || sortBy.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "appliedAt");
        }

        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(sortBy.trim());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sortBy value. Accepted values are ASC and DESC."
            );
        }

        return Sort.by(direction, "aiScore");
    }
    private List<ApplicationNote> getNotes(Long applicationId) {
        return applicationNoteRepository
                .findByApplication_IdOrderByCreatedAtAsc(applicationId);
    }
}
