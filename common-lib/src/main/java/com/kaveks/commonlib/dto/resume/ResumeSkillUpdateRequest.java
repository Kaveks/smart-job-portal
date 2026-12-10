package com.kaveks.resumeservice.payload;

import com.kaveks.commonlib.domain.resume.SkillProficiency;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeSkillUpdateRequest {

    @Size(max = 100, message = "Skill name cannot exceed 100 characters")
    private String name;

    private SkillProficiency proficiency;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Integer yearsOfExperience;

    @Min(value = 0, message = "Display order cannot be negative")
    private Integer displayOrder;
}