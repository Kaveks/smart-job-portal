package com.kaveks.commonlib.dto.jobapplication;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationNoteResponse {

    private Long id;

    private Long applicationId;

    private Long addedBy;

    private String content;

    private LocalDateTime createdAt;
}