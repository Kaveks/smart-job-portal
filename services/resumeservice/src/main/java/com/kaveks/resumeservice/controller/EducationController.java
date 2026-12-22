package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.dto.resume.EducationRequest;
import com.kaveks.commonlib.dto.resume.EducationResponse;
import com.kaveks.commonlib.dto.resume.EducationUpdateRequest;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.service.EducationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class EducationController {

    private final EducationService educationService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping("/resumes/{resumeId}/education")
    public ResponseEntity<List<EducationResponse>> addEducation(
            @PathVariable Long resumeId,
            @Valid @RequestBody List<@Valid EducationRequest> requests,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<EducationResponse> response = educationService.addEducation(
                resumeId,
                candidateId,
                requests

        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/resumes/{resumeId}/education")
    public ResponseEntity<List<EducationResponse>> getResumeEducation(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<EducationResponse> response =
                educationService.getResumeEducation(resumeId, candidateId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/education/{educationId}")
    public ResponseEntity<EducationResponse> getEducationById(
            @PathVariable Long educationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        EducationResponse response = educationService.getEducationById(
                educationId,
                candidateId
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/education/{educationId}")
    public ResponseEntity<EducationResponse> updateEducation(
            @PathVariable Long educationId,
            @Valid @RequestBody EducationUpdateRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        EducationResponse response = educationService.updateEducation(
                educationId,
                candidateId,
                request
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/education/{educationId}")
    public ResponseEntity<Void> deleteEducation(
            @PathVariable Long educationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        educationService.deleteEducation(educationId, candidateId);

        return ResponseEntity.noContent().build();
    }
}