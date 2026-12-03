
package com.kaveks.commonlib.dto.job;

import com.kaveks.commonlib.domain.job.ExperienceLevel;
import com.kaveks.commonlib.domain.job.JobStatus;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryResponse;
import com.kaveks.commonlib.dto.jobskill.JobSkillResponse;
import com.kaveks.commonlib.dto.jobtag.JobTagResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record JobResponse(

        Long id,
        String title,
        String description,
        String requirements,
        String responsibilities,
        Long companyId,
        JobLocationResponse location,
        String benefits,
        JobCategoryResponse category,
        SalaryRangeResponse salaryRange,
        Set<JobTagResponse> tags,
        Set<JobSkillResponse> skills,
        ExperienceLevel experienceLevel,
        JobStatus status,
        Integer openings,
        LocalDate deadline,
        LocalDateTime closedAt,
        LocalDateTime publishedAt,
        LocalDateTime expiredAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}
