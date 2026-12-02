package com.example.controller;

import com.example.domain.UserRole;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/hello")
    public String home(){
        return "Company "+ UserRole.ROLE_EMPLOYER;
    }
}
