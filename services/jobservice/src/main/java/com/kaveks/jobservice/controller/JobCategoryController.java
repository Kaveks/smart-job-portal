package com.kaveks.jobservice.controller;

import com.kaveks.commonlib.domain.user.UserRole;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryRequest;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryResponse;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryUpdateRequest;
import com.kaveks.commonweb.security.annotation.AllowedRoles;
import com.kaveks.jobservice.service.JobCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/job-categories")
@RequiredArgsConstructor
public class JobCategoryController {
    private final JobCategoryService jobCategoryService;

    // Public endpoints

    @GetMapping
    public ResponseEntity<List<JobCategoryResponse>> getAllCategories() {

        return ResponseEntity.ok(
                jobCategoryService.getAllCategories()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobCategoryResponse> getCategoryById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                jobCategoryService.getCategoryById(id)
        );
    }

    @GetMapping("/roots")
    public ResponseEntity<List<JobCategoryResponse>> getRootCategories() {

        return ResponseEntity.ok(
                jobCategoryService.getRootCategories()
        );
    }

    @GetMapping("/{parentId}/subcategories")
    public ResponseEntity<List<JobCategoryResponse>> getSubcategories(
            @PathVariable Long parentId
    ) {

        return ResponseEntity.ok(
                jobCategoryService.getSubcategories(parentId)
        );
    }

    // Admin endpoints

    @PostMapping
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<JobCategoryResponse> createCategory(
            @Valid @RequestBody JobCategoryRequest request
    ) {

        JobCategoryResponse response =
                jobCategoryService.createCategory(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/{id}")
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<JobCategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody JobCategoryUpdateRequest request
    ) {

        return ResponseEntity.ok(
                jobCategoryService.updateCategory(id, request)
        );
    }

    @PatchMapping("/{id}/activate")
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<Void> activateCategory(
            @PathVariable Long id
    ) {

        jobCategoryService.activateCategory(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @AllowedRoles(UserRole.ROLE_ADMIN)
    public ResponseEntity<Void> deactivateCategory(
            @PathVariable Long id
    ) {

        jobCategoryService.deactivateCategory(id);

        return ResponseEntity.noContent().build();
    }
}
