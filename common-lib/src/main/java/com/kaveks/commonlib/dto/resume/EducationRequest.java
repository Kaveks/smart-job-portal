package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.domain.resume.EducationLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class EducationRequest {

    @NotBlank(message = "Institution is required")
    @Size(max = 200, message = "Institution cannot exceed 200 characters")
    private String institution;

    @NotNull(message = "Education level is required")
    private EducationLevel level;

    @NotBlank(message = "Qualification is required")
    @Size(max = 200, message = "Qualification cannot exceed 200 characters")
    private String qualification;

    @Size(max = 150, message = "Field of study cannot exceed 150 characters")
    private String fieldOfStudy;

    @Size(max = 100, message = "Grade cannot exceed 100 characters")
    private String grade;

    @NotNull(message = "Start date is required")
    @PastOrPresent(message = "Start date cannot be in the future")
    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isCurrent;

    private String description;

    @Min(value = 0, message = "Display order cannot be negative")
    @Max(value = 1000, message = "Display order cannot exceed 1000")
    private Integer displayOrder;
}