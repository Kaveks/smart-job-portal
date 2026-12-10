package com.kaveks.commonlib.dto.resume;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long id,
        String title,
        String description,
        List<String> technologies,
        String projectUrl,
        String sourceUrl,
        LocalDate startDate,
        LocalDate endDate,
        Boolean isOngoing,
        Integer displayOrder,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}