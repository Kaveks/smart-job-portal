package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.dto.resume.LanguageRequest;
import com.kaveks.commonlib.dto.resume.LanguageResponse;
import com.kaveks.commonlib.dto.resume.LanguageUpdateRequest;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.service.LanguageService;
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
public class LanguageController {

    private final LanguageService languageService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping("/resumes/{resumeId}/languages")
    public ResponseEntity<List<LanguageResponse>> addLanguage(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody List<@Valid LanguageRequest> requests
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<LanguageResponse> response = languageService.addLanguage(
                resumeId,
                candidateId,
                requests
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/resumes/{resumeId}/languages")
    public ResponseEntity<List<LanguageResponse>> getResumeLanguages(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                languageService.getResumeLanguages(resumeId, candidateId)
        );
    }

    @GetMapping("/languages/{languageId}")
    public ResponseEntity<LanguageResponse> getLanguageById(
            @PathVariable Long languageId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                languageService.getLanguageById(languageId, candidateId)
        );
    }

    @PatchMapping("/languages/{languageId}")
    public ResponseEntity<LanguageResponse> updateLanguage(
            @PathVariable Long languageId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody LanguageUpdateRequest request
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                languageService.updateLanguage(
                        languageId,
                        candidateId,
                        request
                )
        );
    }

    @DeleteMapping("/languages/{languageId}")
    public ResponseEntity<Void> deleteLanguage(
            @PathVariable Long languageId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        languageService.deleteLanguage(languageId, candidateId);

        return ResponseEntity.noContent().build();
    }
}