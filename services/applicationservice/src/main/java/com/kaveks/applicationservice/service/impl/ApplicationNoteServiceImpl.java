package com.kaveks.applicationservice.service.impl;

import com.kaveks.applicationservice.mapper.ApplicationNoteMapper;
import com.kaveks.applicationservice.model.Application;
import com.kaveks.applicationservice.model.ApplicationNote;
import com.kaveks.applicationservice.payload.ApplicationNoteRequest;
import com.kaveks.applicationservice.repository.ApplicationNoteRepository;
import com.kaveks.applicationservice.repository.ApplicationRepository;
import com.kaveks.applicationservice.service.ApplicationNoteService;
import com.kaveks.commonlib.dto.jobapplication.ApplicationNoteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationNoteServiceImpl implements ApplicationNoteService {

    private final ApplicationNoteRepository applicationNoteRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationNoteMapper applicationNoteMapper;

    @Override
    public ApplicationNoteResponse addApplicationNote(
            Long applicationId,
            Long employerId,
            ApplicationNoteRequest request
    ) {
        Application application = verifyEmployerOwnership(
                applicationId,
                employerId
        );

        ApplicationNote note = ApplicationNote.builder()
                .application(application)
                .addedBy(employerId)
                .content(request.getContent())
                .build();

        ApplicationNote savedNote = applicationNoteRepository.save(note);

        return applicationNoteMapper.toResponse(savedNote);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationNoteResponse> getNotesByApplication(
            Long applicationId,
            Long employerId
    ) {
        verifyEmployerOwnership(applicationId, employerId);

        return applicationNoteRepository
                .findByApplication_IdOrderByCreatedAtAsc(applicationId)
                .stream()
                .map(applicationNoteMapper::toResponse)
                .toList();
    }

    @Override
    public void deleteNote(
            Long applicationId,
            Long noteId,
            Long employerId
    ) {
        verifyEmployerOwnership(applicationId, employerId);

        ApplicationNote note = applicationNoteRepository
                .findByIdAndApplication_Id(noteId, applicationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application note not found"
                ));

        applicationNoteRepository.delete(note);
    }

    private Application verifyEmployerOwnership(
            Long applicationId,
            Long employerId
    ) {
        return applicationRepository
                .findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found or you are not authorized to access it"
                ));
    }
}