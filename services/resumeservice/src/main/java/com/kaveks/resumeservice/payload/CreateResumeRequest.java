package com.kaveks.resumeservice.payload;

import com.kaveks.commonlib.domain.resume.ResumeTemplate;
import com.kaveks.commonlib.domain.resume.ResumeVisibility;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateResumeRequest {

    @NotBlank(message = "title is required")
    private String title;

    private ResumeTemplate template;

    private ResumeVisibility visibility;

    private Boolean isDefault;
}