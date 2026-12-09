package com.example.controller;

import com.example.dto.response.ResumeResponse;
import com.example.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume")
public class ResumeController {
    private final ResumeService resumeService;


    @GetMapping("/{id}")
    public ResponseEntity<List<ResumeResponse>> getMyResumes(
            @PathVariable("id") Long id
    ){

        return ResponseEntity.ok(resumeService.getMyResumes(id));

    }

}
