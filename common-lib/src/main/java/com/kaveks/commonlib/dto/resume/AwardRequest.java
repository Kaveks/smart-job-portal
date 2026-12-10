
package com.kaveks.commonlib.dto.resume;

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
public class AwardRequest {

    @NotBlank(message = "Award title is required")
    @Size(max = 200, message = "Award title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Issuing organization is required")
    @Size(max = 200, message = "Issuing organization must not exceed 200 characters")
    private String issuingOrganization;

    @NotNull(message = "Issue date is required")
    @PastOrPresent(message = "Issue date cannot be in the future")
    private LocalDate issueDate;

    private String description;

    @Min(value = 0, message = "Display order cannot be negative")
    @Max(value = 1000, message = "Display order cannot exceed 1000")
    private Integer displayOrder = 0;
}
