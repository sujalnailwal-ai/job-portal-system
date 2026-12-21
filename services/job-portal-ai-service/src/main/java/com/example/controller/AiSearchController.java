package com.example.controller;

import com.example.payload.AiJobSearchFilters;
import com.example.payload.AiJobSearchRequest;
import com.example.payload.AiJobSearchResponse;
import com.example.service.AiSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/search")
public class AiSearchController {

    private final AiSearchService aiSearchService;

    @PostMapping("/jobs")
    public ResponseEntity<AiJobSearchResponse> searchJobs(
            @RequestBody @Valid AiJobSearchRequest request
    ) {
        return ResponseEntity.ok(aiSearchService.searchJobs(request));
    }

    @PostMapping("/jobs/parse")
    public ResponseEntity<AiJobSearchFilters> parseJobSearchQuery(
            @RequestBody @Valid AiJobSearchRequest request
    ) {
        return ResponseEntity.ok(aiSearchService.parseSearchQuery(request.getQuery()));
    }
}
