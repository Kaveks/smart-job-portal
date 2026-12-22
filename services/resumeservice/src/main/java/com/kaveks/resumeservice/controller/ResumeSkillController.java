package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.dto.resume.ResumeSkillRequest;
import com.kaveks.commonlib.dto.resume.ResumeSkillResponse;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.payload.ResumeSkillUpdateRequest;
import com.kaveks.resumeservice.service.ResumeSkillService;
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
public class ResumeSkillController {

    private final ResumeSkillService resumeSkillService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping("/resumes/{resumeId}/skills")
    public ResponseEntity<List<ResumeSkillResponse>> addSkills(
            @PathVariable Long resumeId,
            @Valid @RequestBody List<@Valid ResumeSkillRequest> requests,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<ResumeSkillResponse> response = resumeSkillService.addSkills(
                resumeId,
                candidateId,
                requests
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/resumes/{resumeId}/skills")
    public ResponseEntity<List<ResumeSkillResponse>> getResumeSkills(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<ResumeSkillResponse> response =
                resumeSkillService.getResumeSkills(resumeId, candidateId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/resume-skills/{skillId}")
    public ResponseEntity<ResumeSkillResponse> getSkillById(
            @PathVariable Long skillId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        ResumeSkillResponse response = resumeSkillService.getSkillById(
                skillId,
                candidateId
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/resume-skills/{skillId}")
    public ResponseEntity<ResumeSkillResponse> updateSkill(
            @PathVariable Long skillId,
            @Valid @RequestBody ResumeSkillUpdateRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        ResumeSkillResponse response = resumeSkillService.updateSkill(
                skillId,
                candidateId,
                request
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/resume-skills/{skillId}")
    public ResponseEntity<Void> deleteSkill(
            @PathVariable Long skillId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        resumeSkillService.deleteSkill(skillId, candidateId);

        return ResponseEntity.noContent().build();
    }
}