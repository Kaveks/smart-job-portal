package com.kaveks.commonlib.dto.resume;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class ProjectUpdateRequest {

    @Size(max = 200, message = "Project title must not exceed 200 characters")
    private String title;

    private String description;

    private List<
            @Size(max = 100, message = "Technology must not exceed 100 characters")
                    String
            > technologies;

    @Size(max = 500, message = "Project URL must not exceed 500 characters")
    private String projectUrl;

    @Size(max = 500, message = "Source URL must not exceed 500 characters")
    private String sourceUrl;

    @PastOrPresent(message = "Project start date cannot be in the future")
    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isOngoing;

    @Min(value = 0, message = "Display order cannot be negative")
    @Max(value = 1000, message = "Display order cannot exceed 1000")
    private Integer displayOrder;

    @AssertTrue(message = "End date must be null when the project is ongoing")
    public boolean isEndDateValid() {
        return !Boolean.TRUE.equals(isOngoing) || endDate == null;
    }
}