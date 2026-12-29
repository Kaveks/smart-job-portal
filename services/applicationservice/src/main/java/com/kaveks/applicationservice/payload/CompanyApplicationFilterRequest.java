package com.kaveks.applicationservice.payload;

import com.kaveks.commonlib.domain.jobapplication.AiShortlistStatus;
import com.kaveks.commonlib.domain.jobapplication.ApplicationStatus;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CompanyApplicationFilterRequest {
    private Long jobId;
    private ApplicationStatus status;
    private Boolean isStarred;
    private AiShortlistStatus aiShortlistStatus;
    private BigDecimal minAiScore;
    private String sortBy;
}
