
package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.dto.resume.UpdateWorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.WorkExperienceRequest;
import com.kaveks.commonlib.dto.resume.WorkExperienceResponse;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.service.WorkExperienceService;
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
public class WorkExperienceController {

    private final WorkExperienceService workExperienceService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping("/resumes/{resumeId}/work-experiences")
    public ResponseEntity<List<WorkExperienceResponse>> addWorkExperience(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody List<@Valid WorkExperienceRequest> requests
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);
        List<WorkExperienceResponse> response =
                workExperienceService.addWorkExperience(
                        resumeId,
                        candidateId,
                        requests
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/resumes/{resumeId}/work-experiences")
    public ResponseEntity<List<WorkExperienceResponse>> getWorkExperiences(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                workExperienceService.getWorkExperiences(
                        resumeId,
                        candidateId
                )
        );
    }

    @GetMapping("/work-experiences/{workExperienceId}")
    public ResponseEntity<WorkExperienceResponse> getWorkExperience(
            @PathVariable Long workExperienceId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                workExperienceService.getWorkExperience(
                        workExperienceId,
                        candidateId
                )
        );
    }

    @PatchMapping("/work-experiences/{workExperienceId}")
    public ResponseEntity<WorkExperienceResponse> updateWorkExperience(
            @PathVariable Long workExperienceId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateWorkExperienceRequest request
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                workExperienceService.updateWorkExperience(
                        workExperienceId,
                        candidateId,
                        request
                )
        );
    }

    @DeleteMapping("/work-experiences/{workExperienceId}")
    public ResponseEntity<Void> deleteWorkExperience(
            @PathVariable Long workExperienceId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        workExperienceService.deleteWorkExperience(
                workExperienceId,
                candidateId
        );

        return ResponseEntity.noContent().build();
    }


}
