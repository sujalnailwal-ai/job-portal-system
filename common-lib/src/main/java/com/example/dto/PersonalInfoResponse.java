package com.example.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonalInfoResponse {

    private String firstName;
    private String lastName;

    private String headline;

    private String email;

    private String phone;

    private String city;
    private String country;

    private String linkedInUrl;
    private String githubUrl;
    private String portfolioUrl;
    private String websiteUrl;

}
