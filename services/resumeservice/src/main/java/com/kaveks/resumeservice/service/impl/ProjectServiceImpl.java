package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.dto.resume.ProjectRequest;
import com.kaveks.commonlib.dto.resume.ProjectResponse;
import com.kaveks.commonlib.dto.resume.ProjectUpdateRequest;
import com.kaveks.resumeservice.mapper.ProjectMapper;
import com.kaveks.resumeservice.model.Project;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.repository.ProjectRepository;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.service.ProjectService;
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
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ResumeRepository resumeRepository;
    private final ProjectMapper projectMapper;

    @Override
    @Transactional
    public List<ProjectResponse> addProject(
            Long resumeId,
            Long candidateId,
            List<ProjectRequest> requests
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        requests.forEach(request -> validateDates(
                request.getStartDate(),
                request.getEndDate(),
                request.getIsOngoing()
        ));

        List<Project> projects = requests.stream()
                .map(request -> projectMapper.toEntity(request, resume))
                .toList();

        List<Project> savedProjects = projectRepository.saveAll(projects);

        return savedProjects.stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getResumeProjects(
            Long resumeId,
            Long candidateId
    ) {
        getOwnedResume(resumeId, candidateId);

        return projectRepository
                .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                .stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(
            Long projectId,
            Long candidateId
    ) {
        Project project = getOwnedProject(projectId, candidateId);

        return projectMapper.toResponse(project);
    }

    @Override
    public ProjectResponse updateProject(
            Long projectId,
            Long candidateId,
            ProjectUpdateRequest request
    ) {
        Project project = getOwnedProject(projectId, candidateId);

        projectMapper.updateProject(project, request);

        validateDates(
                project.getStartDate(),
                project.getEndDate(),
                project.getIsOngoing()
        );

        Project updatedProject = projectRepository.save(project);

        return projectMapper.toResponse(updatedProject);
    }

    @Override
    public void deleteProject(
            Long projectId,
            Long candidateId
    ) {
        Project project = getOwnedProject(projectId, candidateId);

        projectRepository.delete(project);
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

    private Project getOwnedProject(
            Long projectId,
            Long candidateId
    ) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"
                ));

        getOwnedResume(project.getResume().getId(), candidateId);

        return project;
    }

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate,
            Boolean isOngoing
    ) {
        if (startDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project start date is required"
            );
        }

        if (startDate.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project start date cannot be in the future"
            );
        }

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project end date cannot be before its start date"
            );
        }

        if (Boolean.TRUE.equals(isOngoing) && endDate != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date must be null for an ongoing project"
            );
        }
    }
}