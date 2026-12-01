package com.example.service;


import com.example.dto.response.UserResponse;
import com.example.model.User;
import com.example.payload.UpdateUserRequest;

import java.util.List;

public interface UserService {

    User getUserByEmail(String email) throws Exception;

    User getUserById(Long id) throws Exception;

    List<User> getAllUser();

    UserResponse updateProfile(String email, UpdateUserRequest req);

//    admin action

    UserResponse suspendUser(Long id);
    UserResponse activateUser(Long id);
    UserResponse deleteUser(Long id);

}
