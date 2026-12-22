package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.dto.resume.EducationRequest;
import com.kaveks.commonlib.dto.resume.EducationResponse;
import com.kaveks.commonlib.dto.resume.EducationUpdateRequest;
import com.kaveks.resumeservice.mapper.EducationMapper;
import com.kaveks.resumeservice.model.Education;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.repository.EducationRepository;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.service.EducationService;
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
public class EducationServiceImpl implements EducationService {

    private final EducationRepository educationRepository;
    private final ResumeRepository resumeRepository;
    private final EducationMapper educationMapper;
    @Override
    @Transactional
    public List<EducationResponse> addEducation(
            Long resumeId,
            Long candidateId,
            List<EducationRequest> requests
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        requests.forEach(request -> {
            boolean isCurrent = Boolean.TRUE.equals(request.getIsCurrent());

            validateDates(
                    request.getStartDate(),
                    request.getEndDate(),
                    isCurrent
            );
        });

        List<Education> educations = requests.stream()
                .map(request -> educationMapper.toEntity(request, resume))
                .toList();

        List<Education> savedEducations = educationRepository.saveAll(educations);

        return savedEducations.stream()
                .map(educationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EducationResponse> getResumeEducation(
            Long resumeId,
            Long candidateId
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        return educationRepository
                .findAllByResume_IdOrderByDisplayOrderAsc(resume.getId())
                .stream()
                .map(educationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EducationResponse getEducationById(
            Long educationId,
            Long candidateId
    ) {
        Education education = getOwnedEducation(educationId, candidateId);

        return educationMapper.toResponse(education);
    }

    @Override
    public EducationResponse updateEducation(
            Long educationId,
            Long candidateId,
            EducationUpdateRequest request
    ) {
        Education education = getOwnedEducation(educationId, candidateId);

        // Prevent contradictory values in the same PATCH request.
        if (Boolean.TRUE.equals(request.getIsCurrent())
                && request.getEndDate() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be provided for current education"
            );
        }

        educationMapper.updateEducation(education, request);

        validateDates(
                education.getStartDate(),
                education.getEndDate(),
                Boolean.TRUE.equals(education.getIsCurrent())
        );

        Education updatedEducation = educationRepository.save(education);

        return educationMapper.toResponse(updatedEducation);
    }

    @Override
    public void deleteEducation(
            Long educationId,
            Long candidateId
    ) {
        Education education = getOwnedEducation(educationId, candidateId);

        educationRepository.delete(education);
    }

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

    private Education getOwnedEducation(
            Long educationId,
            Long candidateId
    ) {
        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Education record not found"
                ));

        // Verify ownership through the parent resume.
        getOwnedResume(education.getResume().getId(), candidateId);

        return education;
    }

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate,
            boolean isCurrent
    ) {
        if (startDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date is required"
            );
        }

        if (startDate.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be in the future"
            );
        }

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date"
            );
        }

        if (isCurrent && endDate != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current education cannot have an end date"
            );
        }
    }
}