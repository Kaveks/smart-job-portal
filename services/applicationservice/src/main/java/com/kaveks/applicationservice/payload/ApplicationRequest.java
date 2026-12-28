package com.kaveks.applicationservice.payload;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationRequest {

    @NotNull(message = "Job ID is required")
    private Long jobId;

    @NotNull(message = "Resume ID is required")
    private Long resumeId;

    @Size(
            max = 5000,
            message = "Cover letter cannot exceed 5000 characters"
    )
    private String coverLetter;

    @DecimalMin(
            value = "0.0",
            message = "Expected salary cannot be negative"
    )
    private BigDecimal expectedSalary;

    @FutureOrPresent(message = "Available from date cannot be in the past")
    private LocalDate availableFrom;
}