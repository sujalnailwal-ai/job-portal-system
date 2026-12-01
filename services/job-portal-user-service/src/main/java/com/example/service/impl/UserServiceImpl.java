package com.example.service.impl;

import com.example.dto.response.UserResponse;
import com.example.model.User;
import com.example.payload.UpdateUserRequest;
import com.example.repository.UserRepository;
import com.example.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User getUserByEmail(String email) throws Exception {
        User user = userRepository.findByEmail(email);
        if(user==null){
            throw new Exception("Not Found");
        }
        return user;
    }

    @Override
    public User getUserById(Long id) throws Exception {
        return userRepository.findById(id).orElseThrow(()-> new Exception("User Not Found"));
    }

    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    @Override
    public UserResponse updateProfile(String email, UpdateUserRequest req) {
       return null;
    }

    @Override
    public UserResponse suspendUser(Long id) {
        return null;
    }

    @Override
    public UserResponse activateUser(Long id) {
        return null;
    }

    @Override
    public UserResponse deleteUser(Long id) {
        return null;
    }
}
