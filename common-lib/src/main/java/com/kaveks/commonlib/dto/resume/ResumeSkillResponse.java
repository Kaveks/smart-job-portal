package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.domain.resume.SkillProficiency;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ResumeSkillResponse {

    private Long id;
    private String name;
    private SkillProficiency proficiency;
    private Integer yearsOfExperience;
    private Integer displayOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}