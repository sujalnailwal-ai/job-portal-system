package com.example.service.impl;

import com.example.dto.response.JobTagResponse;
import com.example.mapper.JobTagMapper;
import com.example.model.JobTag;
import com.example.payload.JobTagRequest;
import com.example.repository.JobTagRepository;
import com.example.service.JobTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobTagServiceImpl implements JobTagService {


    private final JobTagRepository jobTagRepository;


    @Override
    public JobTagResponse createTag(JobTagRequest req) throws Exception {
        if(jobTagRepository.existsByName(req.getName())){
            throw new Exception("Tag Name already exist");
        }
        String slug = generateUniqueSlug(req.getName());
        JobTag tag = JobTag.builder()
                .name(req.getName())
                .slug(slug)
                .build();
        JobTag saved= jobTagRepository.save(tag);
        return JobTagMapper.toTagResponse(saved);
    }



    @Override
    public List<JobTagResponse> getAllTags() {
        return jobTagRepository.findAll().stream()
                .map(JobTagMapper::toTagResponse)
                .toList();
    }

    @Override
    public JobTagResponse getById(Long id) throws Exception {
        JobTag tag = jobTagRepository.findById(id).orElseThrow(
                ()-> new Exception("Job Tag not found")
        );
        return JobTagMapper.toTagResponse(tag);
    }

    @Override
    public JobTagResponse updateTag(Long id, JobTagRequest request) throws Exception {
        JobTag tag = getTagEntityById(id);
        if (!tag.getName().equals(request.getName())
        && jobTagRepository.existsByName(request.getName())){
            throw new Exception("Tag Name already exist");
        }
        tag.setName(request.getName());
        return JobTagMapper.toTagResponse(jobTagRepository.save(tag));

    }

    @Override
    public void deleteTag(Long id) throws Exception {
        JobTag jobTag = getTagEntityById(id);
        jobTagRepository.delete(jobTag);
    }

    @Override
    public JobTag getTagEntityById(Long id) throws Exception {
        return jobTagRepository.findById(id).orElseThrow(
                ()-> new Exception("Job Tag not found")
        );
    }

    @Override
    public Set<JobTag> getTagsByIds(Set<Long> ids) throws Exception {
        List<JobTag> jobTags = jobTagRepository.findAllById(ids);
        return new HashSet<>(jobTags);
    }


    private String generateUniqueSlug(String name) {
        String base= name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]","")
                .trim().replaceAll("[\\s-]","-");
        if(!jobTagRepository.existsBySlug(base)){
            return base;
        }
        int counter=1;
        while(jobTagRepository.existsBySlug(base+"-"+counter)){
            counter++;
        }
        return base + "-"+counter;
    }

}
