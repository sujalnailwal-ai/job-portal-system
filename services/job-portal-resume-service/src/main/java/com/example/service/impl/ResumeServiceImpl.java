package com.example.service.impl;

import com.example.dto.PersonalInfoResponse;
import com.example.dto.response.ResumeResponse;
import com.example.mapper.ResumeMapper;
import com.example.model.PersonalInfo;
import com.example.model.Resume;
import com.example.payload.CreateResumeRequest;
import com.example.repository.ResumeRepository;
import com.example.service.AwardService;
import com.example.service.CertificateService;
import com.example.service.EducationService;
import com.example.service.LanguageService;
import com.example.service.ProjectService;
import com.example.service.ResumeService;
import com.example.service.ResumeSkillService;
import com.example.service.WorkExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {


    private final ResumeRepository resumeRepository;
    private final WorkExperienceService workExperienceService;
    private final EducationService educationService;
    private final ResumeSkillService resumeSkillService;
    private final ProjectService projectService;
    private final LanguageService languageService;
    private final CertificateService certificateService;
    private final AwardService awardService;


    private static final int MAX_ACTIVE_RESUMES_PER_CANDIDATE = 10;

    @Override
    @Transactional
    public ResumeResponse createResume(Long candidateId, CreateResumeRequest request) {
        if (resumeRepository.findByCandidateIdAndIsActiveTrue(candidateId).size() >= MAX_ACTIVE_RESUMES_PER_CANDIDATE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Maximum limit of " + MAX_ACTIVE_RESUMES_PER_CANDIDATE + " active resumes reached");
        }
        if (Boolean.TRUE.equals(request.getIsDefault())){
            resumeRepository.findByCandidateIdAndIsDefaultTrue(candidateId)
                    .ifPresent(existing -> {
                            existing.setIsDefault(false);
                            resumeRepository.save(existing);
                    });
        }

        Resume resume = Resume.builder()
                .candidateId(candidateId)
                .title(request.getTitle())
                .isActive(true)
                .template(request.getTemplate())
                .visibility(request.getVisibility())
                .isDefault(Boolean.TRUE.equals(request.getIsDefault()))
                .build();
        resume.setCreatedAt(LocalDateTime.now());

        Resume saved =resumeRepository.save(resume);

        return buildFullResponse(saved);


    }

    @Override
    public ResumeResponse getResumeById(Long resumeId, Long candidateId) throws Exception {
        Resume resume = getResumeEntityById(resumeId);
        assertOwner(resume,candidateId);
        return buildFullResponse(resume);
    }



    @Override
    public List<ResumeResponse> getMyResumes(Long candidateId) {
        return resumeRepository.findByCandidateIdAndIsActiveTrue(candidateId).stream()
                .map(this::buildFullResponse).toList();
    }


    @Override
    public ResumeResponse updatePersonalInfo(Long resumeId, Long candidateId, PersonalInfoResponse req) throws Exception {
        Resume resume = getResumeEntityById(resumeId);
        assertOwner(resume,candidateId);
        PersonalInfo info = resume.getPersonalInfo();
        if (info==null) info = new PersonalInfo();

        if(req.getFirstName()!=null) info.setFirstName(req.getFirstName());
        if(req.getLastName()!=null) info.setLastName(req.getLastName());
        if(req.getCity()!=null) info.setCity(req.getCity());
        if(req.getCountry()!=null) info.setCountry(req.getCountry());
        if(req.getEmail()!=null) info.setEmail(req.getEmail());
        if(req.getPhone()!=null) info.setPhone(req.getPhone());
        if(req.getHeadline()!=null) info.setHeadline(req.getHeadline());
        if(req.getLinkedInUrl()!=null) info.setLinkedInUrl(req.getLinkedInUrl());
        if(req.getGithubUrl()!=null) info.setGithubUrl(req.getGithubUrl());
        if(req.getWebsiteUrl()!=null) info.setWebsiteUrl(req.getWebsiteUrl());
        if(req.getPortfolioUrl()!=null) info.setPortfolioUrl(req.getPortfolioUrl());




        resume.setPersonalInfo(info);
        resume.setUpdatedAt(LocalDateTime.now());
        Resume updated =resumeRepository.save(resume);

        return buildFullResponse(updated);


    }

    @Override
    public ResumeResponse updateSummary(Long resumeId, Long candidateId, String summary) throws Exception {
        Resume resume = getResumeEntityById(resumeId);
        assertOwner(resume,candidateId);
        resume.setSummary(summary);
        resume.setUpdatedAt(LocalDateTime.now());
        Resume updated =resumeRepository.save(resume);

        return buildFullResponse(updated);

    }

    @Override
    @Transactional
    public ResumeResponse setDefault(Long resumeId, Long candidateId) throws Exception {
        Resume resume = getResumeEntityById(resumeId);
        assertOwner(resume,candidateId);
        resumeRepository.findByCandidateIdAndIsDefaultTrue(candidateId)
                .ifPresent(existing -> {
                    existing.setIsDefault(false);
                    resumeRepository.save(existing);
                });
        resume.setIsDefault(true);
        resume.setUpdatedAt(LocalDateTime.now());
        Resume updated =resumeRepository.save(resume);

        return buildFullResponse(updated);
    }

    @Override
    @Transactional
    public void deleteResume(Long resumeId, Long candidateId) throws Exception {
        Resume resume = getResumeEntityById(resumeId);
        assertOwner(resume,candidateId);
        resume.setIsActive(false);
        resume.setIsDefault(false);
        resumeRepository.save(resume);

    }


    @Override
    public Resume getResumeEntityById(Long resumeId) throws Exception {
        Resume resume = resumeRepository.findById(resumeId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
        if (!Boolean.TRUE.equals(resume.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found");
        }
        return resume;
    }


    private ResumeResponse buildFullResponse(Resume resume){
        ResumeResponse response = ResumeMapper.toResumeResponse(resume);

        Long resumeId = resume.getId();
        response.setWorkExperience(workExperienceService.getWorkExperiences(resumeId));
        response.setEducations(educationService.getEducations(resumeId));
        response.setSkills(resumeSkillService.getSkills(resumeId));
        response.setProjects(projectService.getAllProjects(resumeId));
        response.setLanguages(languageService.getLanguages(resumeId));
        response.setCertificates(certificateService.getCertificates(resumeId));
        response.setAwards(awardService.getAwards(resumeId));

        return response;
    }


    private void assertOwner(Resume resume, Long candidateId) throws Exception {
        if(!resume.getCandidateId().equals(candidateId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to access this resume");
        }
    }

}
