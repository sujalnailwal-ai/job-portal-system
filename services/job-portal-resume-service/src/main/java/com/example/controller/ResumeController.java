package com.example.controller;

import com.example.dto.PersonalInfoResponse;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.ResumeResponse;
import com.example.payload.CreateResumeRequest;
import com.example.payload.UpdateResumeSummaryRequest;
import com.example.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume")
public class ResumeController {
    private final ResumeService resumeService;


    @PostMapping
    public ResponseEntity<ResumeResponse> createResume(
            @RequestHeader("X-User-Id") Long candidateId,
            @RequestBody @Valid CreateResumeRequest request
            ){
        return  ResponseEntity.status(HttpStatus.CREATED)
                .body(resumeService.createResume(candidateId,request));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ResumeResponse> getResumeById(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("id") Long id
    ) throws Exception {

        return ResponseEntity.ok(resumeService.getResumeById(id,candidateId));

    }


    @GetMapping("/my")
    public ResponseEntity<List<ResumeResponse>> getMyResumes(
            @RequestHeader("X-User-Id") Long candidateId
    ){

        return ResponseEntity.ok(resumeService.getMyResumes(candidateId));

    }


    @PutMapping("/{resumeId}/personal-info")
    public ResponseEntity<ResumeResponse> updatePersonalInfo(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody @Valid PersonalInfoResponse req
            ) throws Exception {

        return ResponseEntity.ok(resumeService.updatePersonalInfo(resumeId,candidateId,req));
    }

    @PatchMapping("/{resumeId}/summary")
    public ResponseEntity<ResumeResponse> updateSummary(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody(required = false) @Valid UpdateResumeSummaryRequest req,
            @RequestParam(value = "req", required = false) String summaryParam
    ) throws Exception {
        String summary = (req != null && req.getSummary() != null && !req.getSummary().isBlank())
                ? req.getSummary()
                : summaryParam;
        if (summary == null || summary.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(resumeService.updateSummary(resumeId, candidateId, summary));
    }


    @PatchMapping("/{resumeId}/default")
    public ResponseEntity<ResumeResponse> setDefault(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId
    ) throws Exception {
        return ResponseEntity.ok(resumeService.setDefault(resumeId,candidateId));
    }

    @DeleteMapping("/{resumeId}")
    public ResponseEntity<ApiResponse> deleteResume(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId
    ) throws Exception {
        resumeService.deleteResume(resumeId,candidateId);
        return ResponseEntity.ok(new ApiResponse("Deleted Successfully",true));
    }



}
