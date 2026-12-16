package com.example.controller;

import com.example.client.GeminiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AiServiceController {

    private final GeminiClient client;

    @GetMapping("/{prompt}")
    public ResponseEntity<String> testAi(@PathVariable("prompt") String prompt) throws Exception {
        String response = client.generateText(prompt);
        return ResponseEntity.ok(response);
    }

}
