package com.example.mapper;

import com.example.dto.response.UserResponse;
import com.example.model.User;

public class UserMapper {
    public static UserResponse toDTO(User user){
        UserResponse res = new UserResponse();
        res.setId(user.getId());
        res.setFullName(user.getFullName());
        res.setCreatedAt(user.getCreatedAt());
        res.setEmail(user.getEmail());
        res.setLastLogin(user.getLastLogin());
        res.setPhone(res.getPhone());
        res.setProfileImage(user.getProfileImage());
        res.setUserRole(user.getUserRole());
        res.setUserStatus(user.getUserStatus());

        return res;

    }
}
