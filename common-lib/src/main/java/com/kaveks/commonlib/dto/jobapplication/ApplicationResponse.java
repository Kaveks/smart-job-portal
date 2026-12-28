package com.kaveks.commonlib.dto.jobapplication;

import com.kaveks.commonlib.domain.jobapplication.AiShortlistStatus;
import com.kaveks.commonlib.domain.jobapplication.ApplicationStatus;
import com.kaveks.commonlib.dto.company.CompanyResponse;
import com.kaveks.commonlib.dto.job.JobResponse;
import com.kaveks.commonlib.dto.user.UserResponse;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponse {
    private Long id;

    private UserResponse candidate;

    private JobResponse job;

    private CompanyResponse company;

    private Long employerId;

    // submission content
    private Long resumeId;

    private String coverLetter;

    private ApplicationStatus status;

    private BigDecimal expectedSalary;

    private LocalDate availableFrom;

    private Boolean isStarred;
    //Related data
    // ToDo
    //private List<ApplicationStatusHistoryResponse> statusHistory;;

    private LocalDateTime withdrawnAt;

    private String withdrawnReason;

    private LocalDateTime appliedAt;

    private LocalDateTime updatedAt;

    //AI screening results
    //TODO
    //private ApplicationScreeningResponse screening;
}
