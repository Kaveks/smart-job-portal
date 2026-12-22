
package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.dto.resume.AwardRequest;
import com.kaveks.commonlib.dto.resume.AwardResponse;
import com.kaveks.commonlib.dto.resume.AwardUpdateRequest;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import com.kaveks.resumeservice.service.AwardService;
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
public class AwardController {

    private final AwardService awardService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping("/resumes/{resumeId}/awards")
    public ResponseEntity<List<AwardResponse>> addAward(
            @PathVariable Long resumeId,
            @Valid @RequestBody List<@Valid AwardRequest> requests,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        List<AwardResponse> response = awardService.addAward(
                resumeId,
                candidateId,
                requests
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/resumes/{resumeId}/awards")
    public ResponseEntity<List<AwardResponse>> getResumeAwards(
            @PathVariable Long resumeId,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                awardService.getResumeAwards(resumeId, candidateId)
        );
    }

    @GetMapping("/awards/{awardId}")
    public ResponseEntity<AwardResponse> getAwardById(
            @PathVariable Long awardId,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                awardService.getAwardById(awardId, candidateId)
        );
    }

    @PatchMapping("/awards/{awardId}")
    public ResponseEntity<AwardResponse> updateAward(
            @PathVariable Long awardId,
            @Valid @RequestBody AwardUpdateRequest request,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        return ResponseEntity.ok(
                awardService.updateAward(
                        awardId,
                        candidateId,
                        request
                )
        );
    }

    @DeleteMapping("/awards/{awardId}")
    public ResponseEntity<Void> deleteAward(
            @PathVariable Long awardId,
            Jwt jwt
    ) {
        Long candidateId = jwtRequestExtractor.extractUserId(jwt);

        awardService.deleteAward(awardId, candidateId);

        return ResponseEntity.noContent().build();
    }
}
