package com.example.controller;


import com.example.dto.response.ApiResponse;
import com.example.dto.response.JobSkillResponse;
import com.example.payload.JobSkillRequest;
import com.example.service.JobSkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/job-skills")
public class JobSkillController {

    private final JobSkillService jobSkillService;

    @PostMapping
    public ResponseEntity<JobSkillResponse> createSkill(
            @RequestBody @Valid JobSkillRequest request
            ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobSkillService.createSkill(request));
    }


    @GetMapping
    public ResponseEntity<List<JobSkillResponse>> getAllSkills(){
        return ResponseEntity.ok(jobSkillService.getAllSkills());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobSkillResponse> getSkillById(
            @PathVariable("id") Long id
    ) throws Exception {
        return ResponseEntity.ok(jobSkillService.getSkillById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobSkillResponse> updateSkill(
            @PathVariable("id") Long id,
            @RequestBody @Valid JobSkillRequest request
    ) throws Exception {
        return ResponseEntity.ok(jobSkillService.updateSkill(id,request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteSkill(
            @PathVariable("id") Long id
    ) throws Exception {
        jobSkillService.deleteSkill(id);
        return ResponseEntity.ok(new ApiResponse("Skill Deleted Successfully",true));
    }




}
