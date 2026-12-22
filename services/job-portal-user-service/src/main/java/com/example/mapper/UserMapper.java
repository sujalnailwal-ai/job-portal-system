package com.example.mapper;

import com.example.dto.response.UserResponse;
import com.example.model.User;

import java.util.List;
import java.util.stream.Collectors;

public class UserMapper {
    public static UserResponse toDTO(User user){
        UserResponse res = new UserResponse();
        res.setId(user.getId());
        res.setFullName(user.getFullName());
        res.setCreatedAt(user.getCreatedAt());
        res.setEmail(user.getEmail());
        res.setLastLogin(user.getLastLogin());
        res.setPhone(user.getPhone());
        res.setProfileImage(user.getProfileImage());
        res.setUserRole(user.getUserRole());
        res.setUserStatus(user.getUserStatus());

        return res;
    }


    public static List<UserResponse> toDtoList(List<User> users){
        return users.stream().map(UserMapper::toDTO).collect(Collectors.toList());
    }



}
