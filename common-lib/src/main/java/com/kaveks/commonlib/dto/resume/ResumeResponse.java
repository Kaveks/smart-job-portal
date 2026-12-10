
package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.domain.resume.ResumeTemplate;
import com.kaveks.commonlib.domain.resume.ResumeVisibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeResponse {

    private Long id;
    private String title;
    private Long candidateId;
    private Integer completionScore;
    private ResumeTemplate template;
    private ResumeVisibility visibility;
    private boolean isDefault;
    private PersonalInfoResponse personalInfo;
    private String summary;

    private List<WorkExperienceResponse> workExperience;
    private List<EducationResponse> education;
    private List<ResumeSkillResponse> skills;
    private List<ProjectResponse> projects;
    private List<CertificationResponse> certifications;
    private List<AwardResponse> awards;
    private List<LanguageResponse> languages;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
