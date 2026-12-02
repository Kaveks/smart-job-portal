package com.kaveks.commonweb.exception;

import lombok.Getter;

@Getter
public class DuplicateJobException extends RuntimeException {

    private final Long jobId;
    private final Long companyId;
    private final String jobTitle;
    public DuplicateJobException(
            String message,
            Long jobId,
            Long companyId,
            String jobTitle) {
        super(message);

        this.jobId = jobId;
        this.companyId = companyId;
        this.jobTitle = jobTitle;
    }

}