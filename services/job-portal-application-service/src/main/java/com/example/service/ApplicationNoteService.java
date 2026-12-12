package com.example.service;

import com.example.dto.response.ApplicationNoteResponse;
import com.example.payload.ApplicationNoteRequest;

import java.util.List;

public interface ApplicationNoteService {
    ApplicationNoteResponse addNote(Long applicationId, Long employerId, ApplicationNoteRequest req) throws Exception;
    List<ApplicationNoteResponse> getNoteByApplication(Long applicationId, Long employerId) throws Exception;
    void deleteNote(Long applicationId, Long noteId, Long employerId) throws Exception;

}
