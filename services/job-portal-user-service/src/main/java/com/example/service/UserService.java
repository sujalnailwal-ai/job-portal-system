package com.example.service;


import com.example.dto.response.UserResponse;
import com.example.model.User;
import com.example.payload.UpdateUserRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    User getUserByEmail(String email) throws Exception;

    User getUserById(Long id) throws Exception;

    Page<User> getAllUsers(Pageable pageable);

    UserResponse updateProfile(String email, UpdateUserRequest req) throws Exception;

//    admin action

    UserResponse suspendUser(Long id) throws Exception;
    UserResponse activateUser(Long id) throws Exception;
    UserResponse deleteUser(Long id) throws Exception;

}
