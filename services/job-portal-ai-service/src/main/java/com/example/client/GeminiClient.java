package com.example.client;

import com.example.config.GeminiProperties;
import com.example.exception.AiServiceException;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class GeminiClient {

    private final Client genAiClient;
    private final GeminiProperties geminiProperties;
    private final ObjectMapper objectMapper;

    public String generateText(String systemInstruction, String prompt) {
        return callModel(
                systemInstruction,
                prompt,
                geminiProperties.getTemperature(),
                geminiProperties.getMaxOutputToken(),
                false
        );
    }

    public String generateText(String systemInstruction, String prompt, double temperature, int maxToken) {
        return callModel(systemInstruction, prompt, temperature, maxToken, false);
    }

    public String generateJson(String systemInstruction, String prompt) {
        return callModel(
                systemInstruction,
                prompt,
                geminiProperties.getTemperature(),
                geminiProperties.getMaxOutputToken(),
                true
        );
    }

    public String generateJson(String systemInstruction, String prompt, double temperature, int maxToken) {
        return callModel(systemInstruction, prompt, temperature, maxToken, true);
    }

    public <T> T generateJsonObject(String systemInstruction, String prompt, Class<T> responseType) {
        String rawJson = generateJson(systemInstruction, prompt);
        return parseJson(rawJson, responseType);
    }

    public <T> T generateJsonObject(
            String systemInstruction,
            String prompt,
            Class<T> responseType,
            double temperature,
            int maxToken
    ) {
        String rawJson = generateJson(systemInstruction, prompt, temperature, maxToken);
        return parseJson(rawJson, responseType);
    }

    private String callModel(
            String systemInstruction,
            String prompt,
            double temperature,
            int maxToken,
            boolean jsonMode
    ) {
        try {
            GenerateContentConfig config = buildConfig(systemInstruction, temperature, maxToken, jsonMode);
            GenerateContentResponse response = genAiClient.models.generateContent(
                    geminiProperties.getModel(),
                    prompt,
                    config
            );
            String text = response != null ? response.text() : null;
            if (text == null || text.isBlank()) {
                throw new AiServiceException("Gemini returned an empty response");
            }
            return text.trim();
        } catch (AiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new AiServiceException("Failed to get response from Gemini: " + e.getMessage(), e);
        }
    }

    private <T> T parseJson(String rawJson, Class<T> responseType) {
        String cleaned = stripMarkdownFence(rawJson);
        try {
            return objectMapper.readValue(cleaned, responseType);
        } catch (JacksonException e) {
            throw new AiServiceException("Failed to parse structured JSON response from Gemini: " + e.getMessage(), e);
        }
    }

    private String stripMarkdownFence(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline != -1) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }

    private GenerateContentConfig buildConfig(
            String systemInstruction,
            double temperature,
            int maxToken,
            boolean jsonMode
    ) {
        GenerateContentConfig.Builder builder = GenerateContentConfig.builder()
                .temperature((float) temperature)
                .maxOutputTokens(maxToken);
        if (systemInstruction != null && !systemInstruction.isBlank()) {
            builder.systemInstruction(
                    Content.fromParts(Part.fromText(systemInstruction))
            );
        }
        if (jsonMode) {
            builder.responseMimeType("application/json");
        }
        return builder.build();
    }
}
