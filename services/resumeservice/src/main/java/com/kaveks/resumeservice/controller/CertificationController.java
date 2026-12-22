package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.dto.resume.CertificationRequest;
import com.kaveks.commonlib.dto.resume.CertificationResponse;
import com.kaveks.commonlib.dto.resume.CertificationUpdateRequest;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.service.CertificationService;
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
public class CertificationController {

    private final CertificationService certificationService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping("/resumes/{resumeId}/certifications")
    public ResponseEntity<List<CertificationResponse>> addCertification(
            @PathVariable Long resumeId,
            @Valid @RequestBody List<@Valid CertificationRequest> requests,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<CertificationResponse> response =
                certificationService.addCertification(
                        resumeId,
                        candidateId,
                        requests
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/resumes/{resumeId}/certifications")
    public ResponseEntity<List<CertificationResponse>> getResumeCertifications(
            @PathVariable Long resumeId,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                certificationService.getResumeCertifications(
                        resumeId,
                        candidateId
                )
        );
    }

    @GetMapping("/certifications/{certificationId}")
    public ResponseEntity<CertificationResponse> getCertificationById(
            @PathVariable Long certificationId,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                certificationService.getCertificationById(
                        certificationId,
                        candidateId
                )
        );
    }

    @PatchMapping("/certifications/{certificationId}")
    public ResponseEntity<CertificationResponse> updateCertification(
            @PathVariable Long certificationId,
            @Valid @RequestBody CertificationUpdateRequest request,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                certificationService.updateCertification(
                        certificationId,
                        candidateId,
                        request
                )
        );
    }

    @DeleteMapping("/certifications/{certificationId}")
    public ResponseEntity<Void> deleteCertification(
            @PathVariable Long certificationId,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        certificationService.deleteCertification(
                certificationId,
                candidateId
        );

        return ResponseEntity.noContent().build();
    }
}