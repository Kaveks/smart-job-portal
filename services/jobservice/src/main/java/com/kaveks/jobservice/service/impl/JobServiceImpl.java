package com.kaveks.jobservice.service.impl;

import com.kaveks.commonlib.domain.job.ExperienceLevel;
import com.kaveks.commonlib.domain.job.JobStatus;
import com.kaveks.commonlib.domain.job.WorkMode;
import com.kaveks.commonlib.dto.job.JobRequest;
import com.kaveks.commonlib.dto.job.JobResponse;
import com.kaveks.commonlib.dto.job.JobUpdateRequest;
import com.kaveks.commonweb.exception.DuplicateJobException;
import com.kaveks.jobservice.config.clients.CompanyServiceClient;
import com.kaveks.jobservice.mapper.JobMapper;
import com.kaveks.jobservice.model.Job;
import com.kaveks.jobservice.model.JobCategory;
import com.kaveks.jobservice.model.JobSkill;
import com.kaveks.jobservice.model.JobTag;
import com.kaveks.jobservice.repository.JobCategoryRepository;
import com.kaveks.jobservice.repository.JobRepository;
import com.kaveks.jobservice.repository.JobSkillRepository;
import com.kaveks.jobservice.repository.JobTagRepository;
import com.kaveks.jobservice.service.JobService;
import com.kaveks.jobservice.specification.JobSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional
public class JobServiceImpl implements JobService {
    private final JobRepository jobRepository;
    private final JobMapper jobMapper;
    private final CompanyServiceClient companyServiceClient;
    private final JobCategoryRepository jobCategoryRepository;
    private final JobSkillRepository jobSkillRepository;
    private final JobTagRepository jobTagRepository;

    @Override
    public JobResponse createJob(String accessToken, JobRequest request) {

        // Verify that the authenticated employer owns the company.
        companyServiceClient.verifyCompanyOwnership(
                request.companyId(),
                accessToken
        );

        // Verify that the company is eligible to publish jobs.
        companyServiceClient.verifyCompanyEligibility(
                request.companyId(),
                accessToken
        );

        // Resolve the active category.
        JobCategory category = findActiveCategory(request.categoryId());

        // Prevent duplicate job creation for the same company.
        validateDuplicateJob(request, category);
        // Resolve submitted tag IDs and ensure all tags are active.
        Set<JobTag> tags = findActiveTags(request.tagIds());
        // Resolve submitted skill IDs and ensure all skills are active.
        Set<JobSkill> skills = findActiveSkills(request.skillIds());

        // Map the request into a Job entity.
        Job job = jobMapper.toJobEntity(request, category,tags, skills);

        // New jobs start as DRAFT.
        job.setStatus(JobStatus.DRAFT);

        // Persist the job.
        Job savedJob = jobRepository.save(job);



        return jobMapper.toJobResponse(savedJob);
    }


    @Override
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = findJobById(id);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Job not found"
            );
        }

        return jobMapper.toJobResponse(job);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobResponse> listJobs(
            Long categoryId,
            Pageable pageable
    ) {
        Page<Job> jobs = categoryId == null
                ? jobRepository.findByStatus(JobStatus.OPEN, pageable)
                : jobRepository.findByStatusAndCategory_Id(
                JobStatus.OPEN,
                categoryId,
                pageable
        );

        return jobs.map(jobMapper::toJobResponse);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<JobResponse> searchJobs(
            String keyword,
            Long categoryId,
            ExperienceLevel experienceLevel,
            WorkMode workMode,
            String city,
            String county,
            String country,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            Pageable pageable
    ) {
        return jobRepository.findAll(
                        JobSpecification.searchJobs(
                                keyword,
                                categoryId,
                                experienceLevel,
                                workMode,
                                city,
                                county,
                                country,
                                minSalary,
                                maxSalary
                        ),
                        pageable
                )
                .map(jobMapper::toJobResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobResponse> getJobsByCompany(
            Long companyId,
            String accessToken,
            Pageable pageable
    ) {
        companyServiceClient.verifyCompanyEligibility(companyId,accessToken);

        return jobRepository.findByCompanyIdAndStatus(
                        companyId,
                        JobStatus.OPEN,
                        pageable
                )
                .map(jobMapper::toJobResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobResponse> getEmployerJobsByCompany(
            Long companyId,
            String accessToken,
            Pageable pageable
    ) {
        // Verify that the authenticated employer owns the company.
        companyServiceClient.verifyCompanyOwnership(
                companyId,
                accessToken
        );

        // Retrieve all jobs belonging to the company.
        return jobRepository.findByCompanyId(companyId, pageable)
                .map(jobMapper::toJobResponse);
    }


    @Override
    public JobResponse updateJob(
            Long id,
            String accessToken,
            JobUpdateRequest request
    ) {
        // Find the existing job.
        Job job = findJobById(id);

        // Verify that the authenticated employer owns the company
        // associated with this job.
        companyServiceClient.verifyCompanyOwnership(
                job.getCompanyId(),
                accessToken
        );
        // fetch category
        JobCategory category = request.categoryId() != null
                ? findActiveCategory(request.categoryId())
                : job.getCategory();

        // Resolve tags only when tagIds are supplied.
        // Null means existing tag assignments remain unchanged.
        Set<JobTag> tags = request.tagIds() != null
                ? findActiveTags(request.tagIds())
                : null;

        // Resolve skills only when skillIds are supplied.
        // Null means existing skill assignments remain unchanged.
        Set<JobSkill> skills = request.skillIds() != null
                ? findActiveSkills(request.skillIds())
                : null;

        // Update editable job fields without changing companyId or status.
        jobMapper.updateJob(job, request, category, tags,skills);

        // Persist and return the updated job.
        Job updatedJob = jobRepository.save(job);

        return jobMapper.toJobResponse(updatedJob);
    }

    @Override
    public void deleteJob(Long id, String accessToken) {
        // Find the existing job.
        Job job = findJobById(id);

        // Verify that the authenticated employer owns its company.
        companyServiceClient.verifyCompanyOwnership(
                job.getCompanyId(),
                accessToken
        );

        // Delete the job.
        jobRepository.delete(job);

    }
    // Used to publish a job or update its status transition.
    @Override
    public JobResponse updateJobStatus(
            Long id,
            String accessToken,
            JobStatus status
    ) {
        // Find the existing job.
        Job job = findJobById(id);

        // Verify that the authenticated employer owns its company.
        companyServiceClient.verifyCompanyOwnership(
                job.getCompanyId(),
                accessToken
        );

        JobStatus currentStatus = job.getStatus();

        // Validate the requested status transition.
        validateStatusTransition(currentStatus, status);

        // Reject requests where the status has not changed.
        if (currentStatus == status) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Job status is already '" + status + "'."
            );
        }

        // Publishing or reopening must happen before the deadline.
        if (status == JobStatus.OPEN) {

            if (job.getDeadline() != null
                    && !job.getDeadline().isAfter(LocalDate.now())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cannot publish or reopen a job whose deadline has passed"
                );
            }

            // Verify company eligibility before publishing or reopening.
            companyServiceClient.verifyCompanyEligibility(
                    job.getCompanyId(),
                    accessToken
            );

            // Record the latest publication timestamp.
            job.setPublishedAt(LocalDateTime.now());
        }

        // Record when the job is closed.
        if (status == JobStatus.CLOSED) {
            job.setClosedAt(LocalDateTime.now());
        }

        // Clear the closure timestamp when reopening a job.
        if (currentStatus == JobStatus.CLOSED
                && status == JobStatus.OPEN) {
            job.setClosedAt(null);
        }

        // Apply the requested status.
        job.setStatus(status);

        // Persist and return the updated job.
        Job updatedJob = jobRepository.save(job);

        return jobMapper.toJobResponse(updatedJob);
    }



    // helper methods
    private Set<JobTag> findActiveTags(Set<Long> tagIds) {

        if (tagIds == null || tagIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one tag must be provided"
            );
        }

        Set<JobTag> tags = new HashSet<>(
                jobTagRepository.findAllById(tagIds)
        );

        Set<Long> foundIds = tags.stream()
                .map(JobTag::getId)
                .collect(Collectors.toSet());

        Set<Long> missingIds = new HashSet<>(tagIds);
        missingIds.removeAll(foundIds);

        Set<Long> inactiveIds = tags.stream()
                .filter(tag -> !tag.isActive())
                .map(JobTag::getId)
                .collect(Collectors.toSet());

        if (!missingIds.isEmpty() || !inactiveIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid tags. Missing IDs: " + missingIds
                            + ", inactive IDs: " + inactiveIds
            );
        }

        return tags;
    }

    private Set<JobSkill> findActiveSkills(Set<Long> skillIds) {

        if (skillIds == null || skillIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one skill must be provided"
            );
        }

        Set<JobSkill> skills = new HashSet<>(
                jobSkillRepository.findAllById(skillIds)
        );

        Set<Long> foundIds = skills.stream()
                .map(JobSkill::getId)
                .collect(Collectors.toSet());

        Set<Long> missingIds = new HashSet<>(skillIds);
        missingIds.removeAll(foundIds);

        Set<Long> inactiveIds = skills.stream()
                .filter(skill -> !skill.isActive())
                .map(JobSkill::getId)
                .collect(Collectors.toSet());

        if (!missingIds.isEmpty() || !inactiveIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid skills. Missing IDs: " + missingIds
                            + ", inactive IDs: " + inactiveIds
            );
        }

        return skills;
    }

    private Job findJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));
    }


    private void validateStatusTransition(
            JobStatus currentStatus,
            JobStatus newStatus
    ) {
        if (newStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Job status is required"
            );
        }

        if (currentStatus == newStatus) {
            return;
        }

        boolean allowed = switch (currentStatus) {
            case DRAFT -> newStatus == JobStatus.OPEN;

            case OPEN ->
                    newStatus == JobStatus.CLOSED
                            || newStatus == JobStatus.FILLED;

            case CLOSED ->
                    newStatus == JobStatus.OPEN
                            || newStatus == JobStatus.FILLED;

            case FILLED, EXPIRED -> false;
        };

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid job status transition from "
                            + currentStatus + " to " + newStatus
            );
        }
    }
    private JobCategory findActiveCategory(Long categoryId) {
        return jobCategoryRepository.findByIdAndActiveTrue(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active job category not found"
                ));
    }

    private void validateDuplicateJob(
            JobRequest request,
            JobCategory category
    ) {
        var location = request.location();

        jobRepository.findDuplicateJob(
                request.companyId(),
                category.getId(),
                normalizeText(request.title()),
                normalizeText(location.city()),
                normalizeText(location.county()),
                normalizeText(location.country()),
                normalizeText(location.workMode().name())
        ).ifPresent(matchingJob -> {
            throw new DuplicateJobException(
                    "This company already has a matching job listing.",
                    matchingJob.getId(),
                    matchingJob.getCompanyId(),
                    matchingJob.getTitle()
            );
        });
    }

    private String normalizeText(String value) {
        return value == null
                ? ""
                : value.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }


}
