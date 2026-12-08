package com.example.mapper;

import com.example.dto.response.JobTagResponse;
import com.example.model.JobTag;

public class JobTagMapper {
    public static JobTagResponse toTagResponse(JobTag tag){
        return JobTagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .build();
    }
}
