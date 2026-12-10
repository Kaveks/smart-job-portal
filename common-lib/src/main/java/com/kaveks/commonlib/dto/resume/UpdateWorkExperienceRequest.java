
package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.dto.job.JobType;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWorkExperienceRequest {

    @Size(max = 150, message = "Company name must not exceed 150 characters")
    private String companyName;

    @Size(max = 150, message = "Job title must not exceed 150 characters")
    private String jobTitle;

    private JobType employmentType;

    @Size(max = 150, message = "Location must not exceed 150 characters")
    private String location;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isCurrent;

    private String description;

    private List<String> technologies;

    private Integer displayOrder;
}
