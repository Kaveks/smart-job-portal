package com.kaveks.jobservice.controller;

import com.kaveks.commonlib.domain.job.SkillCategory;
import com.kaveks.commonlib.dto.jobskill.JobSkillActivationRequest;
import com.kaveks.commonlib.dto.jobskill.JobSkillRequest;
import com.kaveks.commonlib.dto.jobskill.JobSkillResponse;
import com.kaveks.commonlib.dto.jobskill.JobSkillUpdateRequest;
import com.kaveks.jobservice.service.JobSkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
public class JobSkillController {

    private final JobSkillService jobSkillService;

    /**
     * Get all skills, including inactive skills.
     */
    /**
     * Get all skills or filter active skills by category.
     */
    @GetMapping
    public ResponseEntity<List<JobSkillResponse>> getSkills(
            @RequestParam(required = false) SkillCategory category
    ) {
        if (category != null) {
            return ResponseEntity.ok(
                    jobSkillService.getSkillsByCategory(category)
            );
        }

        return ResponseEntity.ok(
                jobSkillService.getAllSkills()
        );
    }

    /**
     * Get active skills only.
     */
    @GetMapping("/active")
    public ResponseEntity<List<JobSkillResponse>> getActiveSkills() {
        return ResponseEntity.ok(jobSkillService.getActiveSkills());
    }


    /**
     * Get a skill by ID.
     */
    @GetMapping("/{skillId}")
    public ResponseEntity<JobSkillResponse> getSkillById(
            @PathVariable Long skillId
    ) {
        return ResponseEntity.ok(
                jobSkillService.getSkillById(skillId)
        );
    }

    /**
     * Create a new skill.
     */
    @PostMapping
    public ResponseEntity<JobSkillResponse> createSkill(
            @Valid @RequestBody JobSkillRequest request
    ) {
        JobSkillResponse response = jobSkillService.createSkill(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Partially update a skill.
     */
    @PatchMapping("/{skillId}")
    public ResponseEntity<JobSkillResponse> updateSkill(
            @PathVariable Long skillId,
            @Valid @RequestBody JobSkillUpdateRequest request
    ) {
        return ResponseEntity.ok(
                jobSkillService.updateSkill(skillId, request)
        );
    }

    /**
     * Activate or deactivate a skill.
     */
    @PatchMapping("/{skillId}/activation")
    public ResponseEntity<JobSkillResponse> updateSkillActivation(
            @PathVariable Long skillId,
            @Valid @RequestBody JobSkillActivationRequest request
    ) {
        return ResponseEntity.ok(
                jobSkillService.updateSkillActivation(skillId, request)
        );
    }
}
