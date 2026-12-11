package com.example.service.impl;

import com.example.dto.response.AwardResponse;
import com.example.model.Award;
import com.example.model.Resume;
import com.example.payload.AddAwardRequest;
import com.example.repository.AwardRepository;
import com.example.repository.ResumeRepository;
import com.example.service.AwardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AwardServiceImpl implements AwardService {

    private final AwardRepository awardRepository;
    private final ResumeRepository resumeRepository;

    @Override
    public AwardResponse addAward(Long resumeId, Long candidateId, AddAwardRequest req) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Award award = Award.builder()
                .resume(resume)
                .awardTitle(req.getAwardTitle())
                .issuingOrganization(req.getIssuingOrganization())
                .issueDate(req.getIssueDate())
                .description(req.getDescription())
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .build();

        Award saved = awardRepository.save(award);
        return mapToResponse(saved);
    }

    @Override
    public List<AwardResponse> getAwards(Long resumeId) {
        return awardRepository.findByResumeIdOrderByDisplayOrderAsc(resumeId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public AwardResponse updateAward(Long awardId, Long resumeId, Long candidateId, AddAwardRequest req) throws Exception {
        Award award = awardRepository.findById(awardId)
                .orElseThrow(() -> new Exception("Award not found"));

        if (!award.getResume().getId().equals(resumeId)) {
            throw new Exception("Award not found for this resume");
        }
        if (!award.getResume().getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        award.setAwardTitle(req.getAwardTitle());
        award.setIssuingOrganization(req.getIssuingOrganization());
        award.setIssueDate(req.getIssueDate());
        award.setDescription(req.getDescription());
        award.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : award.getDisplayOrder());

        Award updated = awardRepository.save(award);
        return mapToResponse(updated);
    }

    @Override
    public void deleteAward(Long awardId, Long resumeId, Long candidateId) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Award award = awardRepository.findById(awardId)
                .orElseThrow(() -> new Exception("Award not found"));

        if (!award.getResume().getId().equals(resumeId)) {
            throw new Exception("Award not found for this resume");
        }

        awardRepository.delete(award);
    }

    private AwardResponse mapToResponse(Award award) {
        return AwardResponse.builder()
                .id(award.getId())
                .awardTitle(award.getAwardTitle())
                .issuingOrganization(award.getIssuingOrganization())
                .issueDate(award.getIssueDate())
                .description(award.getDescription())
                .displayOrder(award.getDisplayOrder())
                .build();
    }
}
