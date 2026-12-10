
package com.kaveks.resumeservice.controller;


import com.kaveks.commonlib.dto.resume.PersonalInfoUpdate;
import com.kaveks.commonlib.dto.resume.ResumeResponse;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.payload.CreateResumeRequest;
import com.kaveks.resumeservice.payload.UpdateResumeSummaryRequest;
import com.kaveks.resumeservice.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping
    public ResponseEntity<ResumeResponse> createResume(
            @Valid @RequestBody CreateResumeRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        ResumeResponse response = resumeService.createResume(request, candidateId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ResumeResponse>> getMyResumes(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(resumeService.getMyResumes(candidateId));
    }

    @GetMapping("/{resumeId}")
    public ResponseEntity<ResumeResponse> getResumeById(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);
        return ResponseEntity.ok(
                resumeService.getResumeById(resumeId, candidateId)
        );
    }

    @PatchMapping("/{resumeId}/personal-info")
    public ResponseEntity<ResumeResponse> updatePersonalInfo(
            @PathVariable Long resumeId,
            @Valid @RequestBody PersonalInfoUpdate request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                resumeService.updatePersonalInfo(resumeId, candidateId, request)
        );
    }

    @PatchMapping("/{resumeId}/summary")
    public ResponseEntity<ResumeResponse> updateSummary(
            @PathVariable Long resumeId,
            @Valid @RequestBody UpdateResumeSummaryRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                resumeService.updateSummary(
                        resumeId,
                        candidateId,
                        request.getSummary()
                )
        );
    }

    @PatchMapping("/{resumeId}/default")
    public ResponseEntity<ResumeResponse> setDefault(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                resumeService.setDefault(resumeId, candidateId)
        );
    }

    @DeleteMapping("/{resumeId}")
    public ResponseEntity<Void> deleteResume(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        resumeService.deleteResume(resumeId, candidateId);

        return ResponseEntity.noContent().build();
    }

}
