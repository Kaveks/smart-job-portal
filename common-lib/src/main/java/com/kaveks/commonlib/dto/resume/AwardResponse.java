
package com.kaveks.commonlib.dto.resume;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AwardResponse(
        Long id,
        String title,
        String issuingOrganization,
        LocalDate issueDate,
        String description,
        Integer displayOrder,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
