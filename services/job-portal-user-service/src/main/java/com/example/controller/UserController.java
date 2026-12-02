package com.example.controller;

import com.example.dto.response.UserResponse;
import com.example.mapper.UserMapper;
import com.example.payload.UpdateUserRequest;
import com.example.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile(
            @RequestHeader("X-USER-EMAIL") String email
    )throws Exception{

        UserResponse res=UserMapper.toDTO(userService.getUserByEmail(email));
        return ResponseEntity.ok(res);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @RequestHeader("X-USER-EMAIL") String email,
            @RequestBody UpdateUserRequest req
            ) throws Exception{
        return ResponseEntity.ok(userService.updateProfile(email,req));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable("userId") Long id
    ) throws Exception{
        UserResponse user = UserMapper.toDTO(userService.getUserById(id));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserResponse>> getAllUser(){
        return ResponseEntity.ok(UserMapper.toDtoList(userService.getAllUsers()));
    }

    @PatchMapping("/{userId}/suspend")
    public ResponseEntity<UserResponse> suspendUser(
            @PathVariable("userId") Long id
    )throws Exception {
        return ResponseEntity.ok(userService.suspendUser(id));
    }

    @PatchMapping("/{userId}/activate")
    public ResponseEntity<UserResponse> activateUser(
            @PathVariable("userId") Long id
    )throws Exception {
        return ResponseEntity.ok(userService.activateUser(id));
    }

    @DeleteMapping("/{userId}/delete")
    public ResponseEntity<UserResponse> deleteUser(
            @PathVariable("userId") Long id
    )throws Exception {
        return ResponseEntity.ok(userService.deleteUser(id));
    }





}
