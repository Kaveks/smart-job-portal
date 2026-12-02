package com.kaveks.commonlib.dto.job;

public record DuplicateJobResponse(
        String detail,
        Long jobId,
        Long companyId,
        String title
) {
}
