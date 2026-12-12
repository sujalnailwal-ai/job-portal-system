package com.example.dto.response;

import com.example.domain.UserRole;
import com.example.domain.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;

    private String fullName;

    private String email;

    private String phone;

    private String profileImage;

    private UserRole userRole;

    private UserStatus userStatus;

    private LocalDateTime createdAt;

    private LocalDateTime lastLogin;

}
