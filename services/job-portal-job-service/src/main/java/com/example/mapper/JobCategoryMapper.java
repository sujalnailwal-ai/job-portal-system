package com.example.mapper;

import com.example.dto.response.JobCategoryResponse;
import com.example.model.JobCategory;

import java.util.List;

public class JobCategoryMapper {

    public static JobCategoryResponse toCategoryResponse(JobCategory category,boolean includeChildren){

        List<JobCategoryResponse> subCategories= null;
        if (includeChildren && category.getSubCategories()!=null){
            subCategories=category.getSubCategories().stream()
                    .map(sub -> toCategoryResponse(sub,false)).toList();
        }


        return JobCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .active(category.getActive())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .parentName(category.getParent() != null ? category.getParent().getName() : null)
                .subCategories(subCategories)
                .createdAt(category.getCreatedAt())
                .build();
    }

}
