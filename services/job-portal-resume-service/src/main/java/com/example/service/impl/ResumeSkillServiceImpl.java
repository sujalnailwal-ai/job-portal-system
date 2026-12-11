package com.example.service.impl;

import com.example.domain.ProficiencyLevel;
import com.example.dto.response.ResumeSkillResponse;
import com.example.model.Resume;
import com.example.model.ResumeSkill;
import com.example.payload.AddResumeSkillRequest;
import com.example.repository.ResumeRepository;
import com.example.repository.ResumeSkillRepository;
import com.example.service.ResumeSkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeSkillServiceImpl implements ResumeSkillService {

    private final ResumeSkillRepository ResumeSkillRepository;
    private final ResumeRepository resumeRepository;

    @Override
    public ResumeSkillResponse addSkill(Long resumeId, Long candidateId, AddResumeSkillRequest req) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        ResumeSkill skill = ResumeSkill.builder()
                .resume(resume)
                .skillName(req.getSkillName())
                .proficiencyLevel(req.getProficiencyLevel() != null ? req.getProficiencyLevel() : ProficiencyLevel.BEGINNER)
                .yearsOfExperience(req.getYearsOfExperience())
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .build();

        ResumeSkill saved = ResumeSkillRepository.save(skill);
        return mapToResponse(saved);
    }

    @Override
    public List<ResumeSkillResponse> getSkills(Long resumeId) {
        return ResumeSkillRepository.findByResumeIdOrderByDisplayOrderAsc(resumeId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ResumeSkillResponse updateSkill(Long skillId, Long resumeId, Long candidateId, AddResumeSkillRequest req) throws Exception {
        ResumeSkill skill = ResumeSkillRepository.findById(skillId)
                .orElseThrow(() -> new Exception("Skill not found"));

        if (!skill.getResume().getId().equals(resumeId)) {
            throw new Exception("Skill not found for this resume");
        }
        if (!skill.getResume().getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        skill.setSkillName(req.getSkillName());
        skill.setProficiencyLevel(req.getProficiencyLevel() != null ? req.getProficiencyLevel() : skill.getProficiencyLevel());
        skill.setYearsOfExperience(req.getYearsOfExperience());
        skill.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : skill.getDisplayOrder());

        ResumeSkill updated = ResumeSkillRepository.save(skill);
        return mapToResponse(updated);
    }

    @Override
    public void deleteSkill(Long skillId, Long resumeId, Long candidateId) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        ResumeSkill skill = ResumeSkillRepository.findById(skillId)
                .orElseThrow(() -> new Exception("Skill not found"));

        if (!skill.getResume().getId().equals(resumeId)) {
            throw new Exception("Skill not found for this resume");
        }

        ResumeSkillRepository.delete(skill);
    }

    private ResumeSkillResponse mapToResponse(ResumeSkill skill) {
        return ResumeSkillResponse.builder()
                .id(skill.getId())
                .skillName(skill.getSkillName())
                .proficiencyLevel(skill.getProficiencyLevel())
                .yearsOfExperience(skill.getYearsOfExperience())
                .displayOrder(skill.getDisplayOrder())
                .build();
    }
}
