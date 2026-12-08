package com.example.service.impl;

import com.example.dto.response.JobCategoryResponse;
import com.example.mapper.JobCategoryMapper;
import com.example.model.JobCategory;
import com.example.payload.JobCategoryRequest;
import com.example.repository.JobCategoryRepository;
import com.example.service.JobCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobCategoryServiceImpl implements JobCategoryService {

    private final JobCategoryRepository jobCategoryRepository;

    @Override
    public JobCategoryResponse createCategory(JobCategoryRequest req) throws Exception {
        if(jobCategoryRepository.existsByName(req.getName())){
            throw new Exception("Category Already exists");
        }
        JobCategory parent = null;
        if (req.getParentId()!=null){
            parent=getCategoryEntityById(req.getParentId());
        }
        String slug=generateUniqueSlug(req.getName());
        JobCategory category = JobCategory.builder()
                .name(req.getName())
                .slug(slug)
                .active(true)
                .description(req.getDescription())
                .iconUrl(req.getIconUrl())
                .parent(parent)
                .build();

        JobCategory saved =jobCategoryRepository.save(category);
        return JobCategoryMapper.toCategoryResponse(saved,true);

    }

    @Override
    public List<JobCategoryResponse> getAllCategories() {
        return jobCategoryRepository.findByActiveTrue().stream()
                .map(c-> JobCategoryMapper.toCategoryResponse(c,false))
                .toList();
    }

    @Override
    public JobCategoryResponse updateCategory(Long id, JobCategoryRequest req) throws Exception {
        JobCategory category = getCategoryEntityById(id);
        if(!category.getName().equals(req.getName())&&jobCategoryRepository.existsByName(req.getName())){

            throw new Exception("Category Already exist");
        }
        JobCategory parent = null;
        if (req.getParentId()!=null){
            if (req.getParentId().equals(id)){
                throw new Exception("Category Cannot be its own Parent");
            }
            parent=getCategoryEntityById(req.getParentId());
        }
        category.setName(req.getName());
        category.setDescription(req.getDescription());
        category.setIconUrl(req.getIconUrl());
        category.setParent(parent);
        JobCategory updated = jobCategoryRepository.save(category);
        return JobCategoryMapper.toCategoryResponse(updated,true);
    }

    @Override
    public JobCategoryResponse getCategoryById(Long id) throws Exception {
        JobCategory job = getCategoryEntityById(id);
        if(!job.getActive()){
            throw new Exception("Category Not Found");
        }
        return JobCategoryMapper.toCategoryResponse(job,true);
    }

    @Override
    public void deleteCategory(Long id) throws Exception {

        JobCategory category = getCategoryEntityById(id);
        category.setActive(false);
        jobCategoryRepository.save(category);

    }

    @Override
    public JobCategory getCategoryEntityById(Long id) throws Exception {
        return jobCategoryRepository.findById(id).orElseThrow(()->
                new Exception("Category not found"));
    }



    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]","")
                .trim().replaceAll("[\\s-]","-");
        if(!jobCategoryRepository.existsBySlug(base)){
            return base;
        }
        int counter=1;
        while(jobCategoryRepository.existsBySlug(base+"-"+counter)){
            counter++;
        }
        return base + "-"+counter;
    }


}
