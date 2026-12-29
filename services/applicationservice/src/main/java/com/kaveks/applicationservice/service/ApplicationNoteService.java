
package com.kaveks.applicationservice.service;

import com.kaveks.applicationservice.payload.ApplicationNoteRequest;
import com.kaveks.commonlib.dto.jobapplication.ApplicationNoteResponse;

import java.util.List;

public interface ApplicationNoteService {

    ApplicationNoteResponse addApplicationNote(
            Long applicationId,
            Long employerId,
            ApplicationNoteRequest request
    );

    List<ApplicationNoteResponse> getNotesByApplication(
            Long applicationId,
            Long employerId
    );

    void deleteNote(
            Long applicationId,
            Long noteId,
            Long employerId
    );
}
