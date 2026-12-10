package com.kaveks.commonlib.dto.resume;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class ProjectRequest {

    @NotBlank(message = "Project title is required")
    @Size(max = 200, message = "Project title must not exceed 200 characters")
    private String title;

    private String description;

    private List<
            @NotBlank(message = "Technology must not be blank")
            @Size(max = 100, message = "Technology must not exceed 100 characters")
                    String
            > technologies;

    @Size(max = 500, message = "Project URL must not exceed 500 characters")
    private String projectUrl;

    @Size(max = 500, message = "Source URL must not exceed 500 characters")
    private String sourceUrl;

    @NotNull(message = "Project start date is required")
    @PastOrPresent(message = "Project start date cannot be in the future")
    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isOngoing = false;

    @Min(value = 0, message = "Display order cannot be negative")
    @Max(value = 1000, message = "Display order cannot exceed 1000")
    private Integer displayOrder = 0;

    @AssertTrue(message = "End date must be null when the project is ongoing")
    public boolean isEndDateValid() {
        return !Boolean.TRUE.equals(isOngoing) || endDate == null;
    }
}