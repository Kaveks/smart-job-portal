package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.LanguageRequest;
import com.kaveks.commonlib.dto.resume.LanguageResponse;
import com.kaveks.commonlib.dto.resume.LanguageUpdateRequest;
import com.kaveks.resumeservice.model.Language;
import com.kaveks.resumeservice.model.Resume;
import org.springframework.stereotype.Component;

@Component
public class LanguageMapper {

    public Language toEntity(
            LanguageRequest request,
            Resume resume
    ) {
        return Language.builder()
                .name(request.getName().trim())
                .proficiency(request.getProficiency())
                .displayOrder(
                        request.getDisplayOrder() != null
                                ? request.getDisplayOrder()
                                : 0
                )
                .resume(resume)
                .build();
    }

    public void updateLanguage(
            Language language,
            LanguageUpdateRequest request
    ) {
        if (request.getName() != null) {
            language.setName(request.getName().trim());
        }

        if (request.getProficiency() != null) {
            language.setProficiency(request.getProficiency());
        }

        if (request.getDisplayOrder() != null) {
            language.setDisplayOrder(request.getDisplayOrder());
        }
    }

    public LanguageResponse toResponse(Language language) {
        return new LanguageResponse(
                language.getId(),
                language.getName(),
                language.getProficiency(),
                language.getDisplayOrder(),
                language.getCreatedAt(),
                language.getUpdatedAt()
        );
    }
}