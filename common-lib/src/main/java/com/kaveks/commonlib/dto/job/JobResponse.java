package com.kaveks.commonlib.dto.job;

import com.kaveks.commonlib.domain.job.ExperienceLevel;
import com.kaveks.commonlib.domain.job.JobStatus;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryResponse;
import com.kaveks.commonlib.dto.jobskill.JobSkillResponse;
import com.kaveks.commonlib.dto.jobtag.JobTagResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {

    private Long id;
    private String title;
    private String description;
    private String requirements;
    private String responsibilities;
    private Long companyId;
    private JobLocationResponse location;
    private String benefits;
    private JobCategoryResponse category;
    private SalaryRangeResponse salaryRange;
    private Set<JobTagResponse> tags;
    private Set<JobSkillResponse> skills;
    private ExperienceLevel experienceLevel;
    private JobStatus status;
    private Integer openings;
    private LocalDate deadline;
    private LocalDateTime closedAt;
    private LocalDateTime publishedAt;
    private LocalDateTime expiredAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}