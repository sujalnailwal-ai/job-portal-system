package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.ProjectResponse;
import com.example.model.Resume;
import com.example.payload.AddProjectRequest;
import com.example.repository.ResumeRepository;
import com.example.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume/{resumeId}/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ResumeRepository resumeRepository;

    @PostMapping
    public ResponseEntity<ProjectResponse> addProject(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody @Valid AddProjectRequest req
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.addProject(resumeId, candidateId, req));
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId
    ) {
        assertOwner(resumeId, candidateId);
        return ResponseEntity.ok(projectService.getAllProjects(resumeId));
    }

    private void assertOwner(Long resumeId, Long candidateId) {
        Resume resume = resumeRepository.findById(resumeId)
                .filter(r -> Boolean.TRUE.equals(r.getIsActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
        if (!resume.getCandidateId().equals(candidateId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to access this resume");
        }
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("projectId") Long projectId,
            @RequestBody @Valid AddProjectRequest req
    ) throws Exception {
        return ResponseEntity.ok(projectService.updateProject(projectId, resumeId, candidateId, req));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse> deleteProject(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("projectId") Long projectId
    ) throws Exception {
        projectService.deleteProject(projectId, resumeId, candidateId);
        return ResponseEntity.ok(new ApiResponse("Deleted Successfully", true));
    }
}
