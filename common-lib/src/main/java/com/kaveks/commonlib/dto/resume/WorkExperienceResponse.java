
package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.dto.job.JobType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkExperienceResponse {

    private Long id;

    private Long resumeId;

    private String companyName;

    private String jobTitle;

    private JobType employmentType;

    private String location;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isCurrent;

    private String description;

    private List<String> technologies;

    private Integer displayOrder;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
