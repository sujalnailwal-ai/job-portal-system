package com.example.controller;

import com.example.payload.AiTextResponse;
import com.example.payload.InterviewQuestionsRequest;
import com.example.payload.InterviewQuestionsResponse;
import com.example.payload.JobDescriptionRequest;
import com.example.payload.JobSkillsSuggestionRequest;
import com.example.payload.JobSkillsSuggestionResponse;
import com.example.service.JobAiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/job")
public class JobAiController {

    private final JobAiService jobAiService;

    @PostMapping("/description")
    public ResponseEntity<AiTextResponse> generateJobDescription(
            @RequestBody @Valid JobDescriptionRequest request
    ) {
        AiTextResponse description = jobAiService.generateJobDescription(request);
        return ResponseEntity.ok(description);
    }

    @PostMapping("/skills")
    public ResponseEntity<JobSkillsSuggestionResponse> suggestSkills(
            @RequestBody @Valid JobSkillsSuggestionRequest request
    ) {
        return ResponseEntity.ok(jobAiService.suggestSkills(request));
    }

    @PostMapping("/interview-questions")
    public ResponseEntity<InterviewQuestionsResponse> generateInterviewQuestions(
            @RequestBody @Valid InterviewQuestionsRequest request
    ) {
        return ResponseEntity.ok(jobAiService.generateInterviewQuestions(request));
    }

    @PostMapping("/{jobId}/description")
    public ResponseEntity<AiTextResponse> generateJobDescriptionById(
            @PathVariable("jobId") Long jobId
    ) {
        return ResponseEntity.ok(jobAiService.generateJobDescriptionById(jobId));
    }

    @PostMapping("/{jobId}/interview-questions")
    public ResponseEntity<InterviewQuestionsResponse> generateInterviewQuestionsByJobId(
            @PathVariable("jobId") Long jobId,
            @RequestParam(value = "questionCount", required = false) Integer questionCount
    ) {
        return ResponseEntity.ok(jobAiService.generateInterviewQuestionsByJobId(jobId, questionCount));
    }
}
