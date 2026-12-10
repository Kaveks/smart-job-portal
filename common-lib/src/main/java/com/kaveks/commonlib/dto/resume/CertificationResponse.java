package com.kaveks.commonlib.dto.resume;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CertificationResponse(
        Long id,
        String name,
        String issuingOrganization,
        String credentialId,
        String credentialUrl,
        LocalDate issueDate,
        LocalDate expirationDate,
        Boolean doesNotExpire,
        String description,
        Integer displayOrder,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}