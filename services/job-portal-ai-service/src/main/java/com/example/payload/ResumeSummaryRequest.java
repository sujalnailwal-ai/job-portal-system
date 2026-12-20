package com.example.payload;

import lombok.Data;

import java.util.List;

@Data
public class ResumeSummaryRequest {

    private String targetJobTitle;
    private List<WorkExperienceInfo> workExperience;
    private List<String> skills;
    private List<EducationInfo> education;
    private Integer yearsOfExperience;



    @Data
    public static class WorkExperienceInfo{
        private String jobTitle;
        private String company;
        private String description;
    }

    @Data
    public static class EducationInfo{
        private String degree;
        private String fieldOfStudy;
        private String institutionName;
    }


}
