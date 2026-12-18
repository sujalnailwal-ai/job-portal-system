package com.example.client;

import com.example.config.GeminiProperties;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeminiClient {

    private final Client genAiClient;

    private final GeminiProperties geminiProperties;

    public String generateText(String systemInstruction,String prompt) throws Exception {
        return callText(systemInstruction,prompt,
                geminiProperties.getTemperature(),
                geminiProperties.getMaxOutputToken());
    }





    public String generateText(String systemInstruction,String prompt,double temperature,int maxToken) throws Exception {
       return callText(systemInstruction,prompt, temperature,maxToken);
    }

    private  String callText(String systemInstruction,
                             String prompt,
                             double temperature,
                             int maxToken) throws Exception{
        try {
            GenerateContentConfig config = buildConfig(systemInstruction,temperature,maxToken,false);
            GenerateContentResponse response = genAiClient.models.generateContent(geminiProperties.getModel(),prompt,config);
            return response.text();
        }catch(Exception e){
            throw new Exception("Failed to get response from Gemini : "+e.getMessage());
        }
    }

    private GenerateContentConfig buildConfig(String systemInstruction, double temperature, int maxToken, boolean jsonMode) {
        GenerateContentConfig.Builder builder = GenerateContentConfig.builder()
                .temperature((float)temperature)
                .maxOutputTokens(maxToken);
        if (systemInstruction!=null && !systemInstruction.isBlank()){
            builder.systemInstruction(
                    Content.fromParts(Part.fromText(systemInstruction))
            );
        }
        if(jsonMode){
            builder.responseMimeType("application/json");
        }
        return builder.build();
    }

}
