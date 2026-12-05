package com.example.controller;

import com.example.domain.UserRole;
import com.example.dto.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping
    public ApiResponse home(){
        return new ApiResponse("Service Working --" + UserRole.ROLE_EMPLOYER
                ,true);
    }
}
