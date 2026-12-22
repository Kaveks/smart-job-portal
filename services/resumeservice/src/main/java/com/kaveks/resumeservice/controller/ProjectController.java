package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.dto.resume.ProjectRequest;
import com.kaveks.commonlib.dto.resume.ProjectResponse;
import com.kaveks.commonlib.dto.resume.ProjectUpdateRequest;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ProjectController {

    private final ProjectService projectService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping("/resumes/{resumeId}/projects")
    public ResponseEntity<List<ProjectResponse>> addProject(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody List<@Valid ProjectRequest> requests
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<ProjectResponse> response = projectService.addProject(
                resumeId,
                candidateId,
                requests
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/resumes/{resumeId}/projects")
    public ResponseEntity<List<ProjectResponse>> getResumeProjects(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                projectService.getResumeProjects(resumeId, candidateId)
        );
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                projectService.getProjectById(projectId, candidateId)
        );
    }

    @PatchMapping("/projects/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ProjectUpdateRequest request
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                projectService.updateProject(
                        projectId,
                        candidateId,
                        request
                )
        );
    }

    @DeleteMapping("/projects/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        projectService.deleteProject(projectId, candidateId);

        return ResponseEntity.noContent().build();
    }
}