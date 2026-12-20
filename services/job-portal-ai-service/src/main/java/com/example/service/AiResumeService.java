package com.example.service;

import com.example.client.GeminiClient;
import com.example.payload.AiTextResponse;
import com.example.payload.ResumeSummaryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiResumeService {

    private final GeminiClient geminiClient;

    public AiTextResponse generateProfessionalSummary(ResumeSummaryRequest req) throws Exception {
        String workExperience = req.getWorkExperience() != null && !req.getWorkExperience().isEmpty()
                ? req.getWorkExperience().stream()
                        .map(exp -> "- " + exp.getJobTitle() + " at " + exp.getCompany() + ": " + exp.getDescription())
                        .collect(Collectors.joining("\n"))
                : "No work experience provided";

        String skills = req.getSkills() != null && !req.getSkills().isEmpty()
                ? String.join(", ", req.getSkills())
                : "Not specified";

        String education = req.getEducation() != null && !req.getEducation().isEmpty()
                ? req.getEducation().stream()
                        .map(edu -> edu.getDegree() + " in " + edu.getFieldOfStudy() + " from " + edu.getInstitutionName())
                        .collect(Collectors.joining(", "))
                : "Not specified";

        String yearsOfExperience = req.getYearsOfExperience() != null
                ? req.getYearsOfExperience() + " years"
                : "Not specified";

        String prompt = """
                Write a professional, ATS-friendly resume summary (3-5 sentences) for a candidate with the following profile:

                Target job title: %s
                Years of experience: %s
                Skills: %s
                Education: %s

                Work experience:
                %s

                Requirements:
                - Write in a confident, professional tone (first person "I")
                - Highlight skills and achievements most relevant to the target role
                - Keep it concise, impactful, and free of fluff
                - Output only the summary text, with no labels, introductions, or markdown
                """.formatted(
                req.getTargetJobTitle() != null ? req.getTargetJobTitle() : "Not specified",
                yearsOfExperience,
                skills,
                education,
                workExperience
        );

        String systemInstruction = """
                You are JOB_AI, an expert resume writer and career coach for a job portal.
                Write compelling, professional, ATS-friendly resume summaries tailored to the target job title.
                Output only the summary text, nothing else.
                """;

        String content = geminiClient.generateText(systemInstruction, prompt);
        return AiTextResponse.builder().content(content).build();
    }

}
