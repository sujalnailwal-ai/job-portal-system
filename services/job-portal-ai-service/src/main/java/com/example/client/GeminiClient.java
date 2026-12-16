package com.example.client;

import com.example.config.GeminiProperties;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeminiClient {

    private final Client genAiClient;

    private final GeminiProperties geminiProperties;

    public String generateText(String prompt) throws Exception {
        return generateText(prompt, geminiProperties.getTemperature(), geminiProperties.getMaxOutputToken());
    }





    public String generateText(String prompt,double temperature,int maxToken) throws Exception {
        try {
            GenerateContentConfig config = GenerateContentConfig.builder()
                    .temperature((float)temperature)
                    .maxOutputTokens(maxToken)
                    .build();


            GenerateContentResponse response = genAiClient.models.generateContent(
                    geminiProperties.getModel(),prompt,config
            );
            return response.text();
        } catch (Exception e) {
            throw new Exception("Failed to get response from gemini "+e.getMessage());
        }
    }
}
