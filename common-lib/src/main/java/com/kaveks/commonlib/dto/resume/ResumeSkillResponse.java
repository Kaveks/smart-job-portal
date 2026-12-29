package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.domain.resume.SkillProficiency;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeSkillResponse {

    private Long id;
    private String name;
    private SkillProficiency proficiency;
    private Integer yearsOfExperience;
    private Integer displayOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}