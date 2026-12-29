package com.kaveks.applicationservice.controller;

import com.kaveks.applicationservice.payload.ApplicationNoteRequest;
import com.kaveks.applicationservice.service.ApplicationNoteService;
import com.kaveks.commonlib.domain.user.UserRole;
import com.kaveks.commonlib.dto.jobapplication.ApplicationNoteResponse;
import com.kaveks.commonweb.security.annotation.AllowedRoles;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/notes")
@RequiredArgsConstructor
@AllowedRoles({UserRole.ROLE_EMPLOYER})
public class ApplicationNoteController {

    private final ApplicationNoteService applicationNoteService;
    private final JwtRequestExtractor jwtRequestExtractor;

    @PostMapping
    public ResponseEntity<ApplicationNoteResponse> addApplicationNote(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationNoteRequest request,
            @AuthenticationPrincipal Jwt jwt
            ) {
        Long employerId = jwtRequestExtractor.extractUserId(jwt);

        ApplicationNoteResponse response =
                applicationNoteService.addApplicationNote(
                        applicationId,
                        employerId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ApplicationNoteResponse>> getNotesByApplication(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long employerId = jwtRequestExtractor.extractUserId(jwt);

        List<ApplicationNoteResponse> response =
                applicationNoteService.getNotesByApplication(
                        applicationId,
                        employerId
                );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable Long applicationId,
            @PathVariable Long noteId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long employerId = jwtRequestExtractor.extractUserId(jwt);

        applicationNoteService.deleteNote(applicationId,noteId, employerId);

        return ResponseEntity.noContent().build();
    }
}