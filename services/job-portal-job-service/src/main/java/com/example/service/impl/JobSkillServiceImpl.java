package com.example.service.impl;

import com.example.dto.response.JobSkillResponse;
import com.example.mapper.JobSkillMapper;
import com.example.model.JobSkill;
import com.example.payload.JobSkillRequest;
import com.example.repository.JobSkillRepository;
import com.example.service.JobSkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobSkillServiceImpl implements JobSkillService {

    private final JobSkillRepository jobSkillRepository;

    @Override
    public JobSkillResponse createSkill(JobSkillRequest req) throws Exception {
        if(jobSkillRepository.existsByName(req.getName())){
            throw new Exception("Skill name already exist");
        }
        String slug = generateUniqueSlug(req.getName());
        JobSkill skill=JobSkill.builder()
                .name(req.getName())
                .active(true)
                .slug(slug)
                .category(req.getCategory())
                .build();
        JobSkill saved = jobSkillRepository.save(skill);
        return JobSkillMapper.toSkillResponse(saved);
    }

    @Override
    public List<JobSkillResponse> getAllSkills() {
        return jobSkillRepository.findByActiveTrue().stream()
                .map(JobSkillMapper::toSkillResponse)
                .toList();
    }

    @Override
    public JobSkillResponse getSkillById(Long id) throws Exception {
        JobSkill skill = jobSkillRepository.findById(id).orElseThrow(()->
                new Exception("Skill Not Found"));
        if(!skill.getActive()){
            throw new Exception("Skill Not Found");
        }
        return JobSkillMapper.toSkillResponse(skill);
    }


    @Override
    public JobSkillResponse updateSkill(Long id, JobSkillRequest req) throws Exception {
        JobSkill skill = jobSkillRepository.findById(id).orElseThrow(()->
                new Exception("Skill Not Found"));

        if(!skill.getActive()){
            throw new Exception("Skill Not Found");
        }

        if (!skill.getName().equals(req.getName())
                && jobSkillRepository.existsByName(req.getName())){
            throw new Exception("Skill name already exist");
        }


        skill.setName(req.getName());
        skill.setCategory(req.getCategory());
        JobSkill updated = jobSkillRepository.save(skill);
        return JobSkillMapper.toSkillResponse(updated);
    }

    @Override
    public void deleteSkill(Long id) throws Exception {
        JobSkill skill = jobSkillRepository.findById(id).orElseThrow(()->
                new Exception("Skill Not Found"));
        skill.setActive(false);
        jobSkillRepository.save(skill);
    }

    @Override
    public Set<JobSkill> getSkillsByIds(Set<Long> ids) {

        return new HashSet<>(jobSkillRepository.findAllById(ids));
    }



    private String generateUniqueSlug(String name) {
        String base= name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]","")
                .trim().replaceAll("[\\s-]","-");
        if(!jobSkillRepository.existsBySlug(base)){
            return base;
        }
        int counter=1;
        while(jobSkillRepository.existsBySlug(base+"-"+counter)){
            counter++;
        }
        return base + "-"+counter;
    }
    
    
}
