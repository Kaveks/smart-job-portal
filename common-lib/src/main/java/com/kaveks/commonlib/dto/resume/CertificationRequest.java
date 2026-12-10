package com.kaveks.commonlib.dto.resume;

import jakarta.validation.constraints.AssertTrue;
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
public class CertificationRequest {

    @NotBlank(message = "Certification name is required")
    @Size(max = 200, message = "Certification name must not exceed 200 characters")
    private String name;

    @NotBlank(message = "Issuing organization is required")
    @Size(max = 200, message = "Issuing organization must not exceed 200 characters")
    private String issuingOrganization;

    @Size(max = 150, message = "Credential ID must not exceed 150 characters")
    private String credentialId;

    @Size(max = 500, message = "Credential URL must not exceed 500 characters")
    private String credentialUrl;

    @NotNull(message = "Issue date is required")
    @PastOrPresent(message = "Issue date cannot be in the future")
    private LocalDate issueDate;

    private LocalDate expirationDate;

    private Boolean doesNotExpire = false;

    private String description;

    @Min(value = 0, message = "Display order cannot be negative")
    @Max(value = 1000, message = "Display order cannot exceed 1000")
    private Integer displayOrder = 0;

    @AssertTrue(message = "Expiration date must be null when certification does not expire")
    public boolean isExpirationDateValid() {
        return !Boolean.TRUE.equals(doesNotExpire)
                || expirationDate == null;
    }
}