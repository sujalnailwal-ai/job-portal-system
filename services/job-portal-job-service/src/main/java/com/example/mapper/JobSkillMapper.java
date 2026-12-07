package com.example.mapper;

import com.example.dto.response.JobSkillResponse;
import com.example.model.JobSkill;

public class JobSkillMapper {
    public static JobSkillResponse toSkillResponse(JobSkill skill){
        return JobSkillResponse.builder()
                .id(skill.getId())
                .name(skill.getName())
                .slug(skill.getSlug())
                .category(skill.getCategory())
                .active(skill.getActive())
                .build();
    }
}
