package com.kaveks.applicationservice.mapper;

import com.kaveks.applicationservice.model.ApplicationNote;
import com.kaveks.commonlib.dto.jobapplication.ApplicationNoteResponse;
import org.springframework.stereotype.Component;

@Component
public class ApplicationNoteMapper {

    public ApplicationNoteResponse toResponse(ApplicationNote note) {
        return ApplicationNoteResponse.builder()
                .id(note.getId())
                .applicationId(note.getApplication().getId())
                .addedBy(note.getAddedBy())
                .content(note.getContent())
                .createdAt(note.getCreatedAt())
                .build();
    }
}