package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.ApplicationNoteResponse;
import com.example.payload.ApplicationNoteRequest;
import com.example.service.ApplicationNoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/applications/{applicationId}/notes")
public class ApplicationNoteController {

    private final ApplicationNoteService applicationNoteService;

    @PostMapping
    public ResponseEntity<ApplicationNoteResponse> addNote(
            @PathVariable("applicationId") Long applicationId,
            @RequestHeader("X-User-Id") Long employerId,
            @RequestBody @Valid ApplicationNoteRequest request
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationNoteService.addNote(applicationId, employerId, request));
    }

    @GetMapping
    public ResponseEntity<List<ApplicationNoteResponse>> getNotes(
            @PathVariable("applicationId") Long applicationId,
            @RequestHeader("X-User-Id") Long employerId
    ) throws Exception {
        return ResponseEntity.ok(applicationNoteService.getNoteByApplication(applicationId, employerId));
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<ApiResponse> deleteNote(
            @PathVariable("applicationId") Long applicationId,
            @PathVariable("noteId") Long noteId,
            @RequestHeader("X-User-Id") Long employerId
    ) throws Exception {
        applicationNoteService.deleteNote(applicationId, noteId, employerId);
        return ResponseEntity.ok(new ApiResponse("Note Deleted Successfully", true));
    }
}
