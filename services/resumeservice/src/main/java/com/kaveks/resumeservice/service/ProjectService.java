package com.kaveks.resumeservice.service;


import com.kaveks.commonlib.dto.resume.ProjectRequest;
import com.kaveks.commonlib.dto.resume.ProjectResponse;
import com.kaveks.commonlib.dto.resume.ProjectUpdateRequest;

import java.util.List;

public interface ProjectService {

    ProjectResponse addProject(
            Long resumeId,
            Long candidateId,
            ProjectRequest request
    );

    List<ProjectResponse> getResumeProjects(
            Long resumeId,
            Long candidateId
    );

    ProjectResponse getProjectById(
            Long projectId,
            Long candidateId
    );

    ProjectResponse updateProject(
            Long projectId,
            Long candidateId,
            ProjectUpdateRequest request
    );

    void deleteProject(
            Long projectId,
            Long candidateId
    );
}