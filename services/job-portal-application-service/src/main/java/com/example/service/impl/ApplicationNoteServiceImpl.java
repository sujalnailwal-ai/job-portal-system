package com.example.service.impl;

import com.example.dto.response.ApplicationNoteResponse;
import com.example.model.Application;
import com.example.model.ApplicationNote;
import com.example.payload.ApplicationNoteRequest;
import com.example.repository.ApplicationNoteRepository;
import com.example.repository.ApplicationRepository;
import com.example.service.ApplicationNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationNoteServiceImpl implements ApplicationNoteService {

    private final ApplicationNoteRepository applicationNoteRepository;
    private final ApplicationRepository applicationRepository;


    @Override
    @Transactional
    public ApplicationNoteResponse addNote(Long applicationId, Long employerId, ApplicationNoteRequest req) throws Exception {
        Application application = getEmployerApplication(applicationId, employerId);

        ApplicationNote note = ApplicationNote.builder()
                .application(application)
                .addedByUserId(employerId)
                .content(req.getContent())
                .createdAt(LocalDateTime.now())
                .build();

        return toResponse(applicationNoteRepository.save(note));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationNoteResponse> getNoteByApplication(Long applicationId, Long employerId) throws Exception {
        getEmployerApplication(applicationId, employerId);

        return applicationNoteRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteNote(Long applicationId, Long noteId, Long employerId) throws Exception {
        getEmployerApplication(applicationId, employerId);

        ApplicationNote note = applicationNoteRepository.findById(noteId)
                .filter(n -> n.getApplication().getId().equals(applicationId))
                .orElseThrow(() -> new Exception("Note not found"));

        applicationNoteRepository.delete(note);
    }

    private Application getEmployerApplication(Long applicationId, Long employerId) throws Exception {
        return applicationRepository.findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new Exception("Application not found"));
    }

    private ApplicationNoteResponse toResponse(ApplicationNote note) {
        return ApplicationNoteResponse.builder()
                .id(note.getId())
                .applicationId(note.getApplication().getId())
                .content(note.getContent())
                .createdAt(note.getCreatedAt())
                .build();
    }
}
