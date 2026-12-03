
package com.kaveks.jobservice.controller;

import com.kaveks.commonlib.domain.user.UserRole;
import com.kaveks.commonlib.dto.jobtag.JobTagActivationRequest;
import com.kaveks.commonlib.dto.jobtag.JobTagRequest;
import com.kaveks.commonlib.dto.jobtag.JobTagResponse;
import com.kaveks.commonlib.dto.jobtag.JobTagUpdateRequest;
import com.kaveks.commonweb.security.annotation.AllowedRoles;
import com.kaveks.jobservice.service.JobTagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/job-tags")
@RequiredArgsConstructor
public class JobTagController {

    private final JobTagService jobTagService;

    // Public endpoints

    @GetMapping
    public ResponseEntity<List<JobTagResponse>> getAllTags() {
        return ResponseEntity.ok(
                jobTagService.getActiveTags()
        );
    }

    @GetMapping("/all")
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<List<JobTagResponse>> getAllTagsIncludingInactive() {
        return ResponseEntity.ok(
                jobTagService.getAllTags()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobTagResponse> getTagById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                jobTagService.getTagById(id)
        );
    }

    // Admin endpoints

    @PostMapping
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<JobTagResponse> createTag(
            @Valid @RequestBody JobTagRequest request
    ) {
        JobTagResponse response = jobTagService.createTag(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/{id}")
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<JobTagResponse> updateTag(
            @PathVariable Long id,
            @Valid @RequestBody JobTagUpdateRequest request
    ) {
        return ResponseEntity.ok(
                jobTagService.updateTag(id, request)
        );
    }

    @PatchMapping("/{id}/activation")
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<JobTagResponse> updateTagActivation(
            @PathVariable Long id,
            @Valid @RequestBody JobTagActivationRequest request
    ) {
        return ResponseEntity.ok(
                jobTagService.updateTagActivation(id, request)
        );
    }
}
