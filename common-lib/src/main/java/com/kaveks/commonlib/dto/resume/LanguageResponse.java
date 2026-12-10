package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.domain.resume.LanguageProficiency;

import java.time.LocalDateTime;

public record LanguageResponse(
        Long id,
        String name,
        LanguageProficiency proficiency,
        Integer displayOrder,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}