
package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.dto.resume.UpdateWorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.WorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.WorkExperienceResponse;
import com.kaveks.resumeservice.mapper.WorkExperienceMapper;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.model.WorkExperience;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.repository.WorkExperienceRepository;
import com.kaveks.resumeservice.service.WorkExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkExperienceServiceImpl implements WorkExperienceService {

    private final WorkExperienceRepository workExperienceRepository;
    private final ResumeRepository resumeRepository;
    private final WorkExperienceMapper workExperienceMapper;

    @Override
    @Transactional
    public List<WorkExperienceResponse> addWorkExperience(
            Long resumeId,
            Long candidateId,
            List<WorkExperienceRequest> requests
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        requests.forEach(request -> {
            boolean isCurrent = Boolean.TRUE.equals(request.getIsCurrent());

            validateDates(
                    request.getStartDate(),
                    isCurrent ? null : request.getEndDate()
            );
        });

        List<WorkExperience> experiences = requests.stream()
                .map(request -> workExperienceMapper.toEntity(request, resume))
                .toList();

        List<WorkExperience> savedExperiences =
                workExperienceRepository.saveAll(experiences);

        return savedExperiences.stream()
                .map(workExperienceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkExperienceResponse> getWorkExperiences(Long resumeId, Long candidateId) {
        getOwnedResume(resumeId, candidateId);

        return workExperienceRepository
                .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                .stream()
                .map(workExperienceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkExperienceResponse getWorkExperience(Long workExperienceId, Long candidateId) {
        WorkExperience workExperience =
                getOwnedWorkExperience(workExperienceId, candidateId);

        return workExperienceMapper.toResponse(workExperience);
    }


    @Override
    public WorkExperienceResponse updateWorkExperience(
            Long workExperienceId,
            Long candidateId,
            UpdateWorkExperienceRequest request
    ) {

        WorkExperience workExperience =
                getOwnedWorkExperience(workExperienceId, candidateId);

        workExperienceMapper.updateWorkExperience(
                workExperience,
                request
        );

        // Validate dates only when date-related fields are supplied.
        if (request.getStartDate() != null
                || request.getEndDate() != null
                || request.getIsCurrent() != null) {

            validateDates(
                    workExperience.getStartDate(),
                    Boolean.TRUE.equals(workExperience.getIsCurrent())
                            ? null
                            : workExperience.getEndDate()
            );
        }

        WorkExperience updatedExperience =
                workExperienceRepository.save(workExperience);

        return workExperienceMapper.toResponse(updatedExperience);
    }


    @Override
    public void deleteWorkExperience(Long workExperienceId, Long candidateId) {
        WorkExperience workExperience =
                getOwnedWorkExperience(workExperienceId, candidateId);

        workExperienceRepository.delete(workExperience);
    }

    // helper methods
    private Resume getOwnedResume(
            Long resumeId,
            Long candidateId
    ) {

        return resumeRepository
                .findByIdAndCandidateIdAndActiveTrue(resumeId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resume not found"
                ));
    }
    private WorkExperience getOwnedWorkExperience(
            Long workExperienceId,
            Long candidateId
    ) {

        return workExperienceRepository
                .findOwnedWorkExperience(
                        workExperienceId,
                        candidateId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Work experience not found"
                ));
    }

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date is required"
            );
        }

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date"
            );
        }
    }
}
