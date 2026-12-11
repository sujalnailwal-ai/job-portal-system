package com.example.service.impl;

import com.example.dto.response.LanguageResponse;
import com.example.model.Language;
import com.example.model.Resume;
import com.example.payload.AddLanguageRequest;
import com.example.repository.LanguageRepository;
import com.example.repository.ResumeRepository;
import com.example.service.LanguageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LanguageServiceImpl implements LanguageService {

    private final LanguageRepository languageRepository;
    private final ResumeRepository resumeRepository;

    @Override
    public LanguageResponse addLanguage(Long resumeId, Long candidateId, AddLanguageRequest req) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Language language = Language.builder()
                .resume(resume)
                .languageName(req.getLanguageName())
                .proficiency(req.getProficiency())
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .build();

        Language saved = languageRepository.save(language);
        return mapToResponse(saved);
    }

    @Override
    public List<LanguageResponse> getLanguages(Long resumeId) {
        return languageRepository.findByResumeIdOrderByDisplayOrderAsc(resumeId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public LanguageResponse updateLanguage(Long languageId, Long resumeId, Long candidateId, AddLanguageRequest req) throws Exception {
        Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new Exception("Language not found"));

        if (!language.getResume().getId().equals(resumeId)) {
            throw new Exception("Language not found for this resume");
        }
        if (!language.getResume().getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        language.setLanguageName(req.getLanguageName());
        language.setProficiency(req.getProficiency());
        language.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : language.getDisplayOrder());

        Language updated = languageRepository.save(language);
        return mapToResponse(updated);
    }

    @Override
    public void deleteLanguage(Long languageId, Long resumeId, Long candidateId) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new Exception("Language not found"));

        if (!language.getResume().getId().equals(resumeId)) {
            throw new Exception("Language not found for this resume");
        }

        languageRepository.delete(language);
    }

    private LanguageResponse mapToResponse(Language language) {
        return LanguageResponse.builder()
                .id(language.getId())
                .languageName(language.getLanguageName())
                .proficiency(language.getProficiency())
                .displayOrder(language.getDisplayOrder())
                .build();
    }
}
