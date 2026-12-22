package com.example.controller;

import com.example.dto.response.UserResponse;
import com.example.mapper.UserMapper;
import com.example.payload.UpdateUserRequest;
import com.example.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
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
            @RequestBody @Valid UpdateUserRequest req
            ) throws Exception{
        return ResponseEntity.ok(userService.updateProfile(email,req));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable("userId") Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @RequestHeader(value = "X-User-Role", required = false) String roles
    ) throws Exception{
        boolean isAdmin = roles != null && Arrays.stream(roles.split(","))
                .map(String::trim)
                .anyMatch("ROLE_ADMIN"::equals);
        if (!isAdmin && (requesterId == null || !requesterId.equals(id))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to view this user profile");
        }
        UserResponse user = UserMapper.toDTO(userService.getUserById(id));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/all")
    public ResponseEntity<Page<UserResponse>> getAllUser(
            @RequestHeader(value = "X-User-Role", required = false) String roles,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        requireAdmin(roles);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(userService.getAllUsers(PageRequest.of(Math.max(page, 0), safeSize)).map(UserMapper::toDTO));
    }

    @PatchMapping("/{userId}/suspend")
    public ResponseEntity<UserResponse> suspendUser(
            @PathVariable("userId") Long id,
            @RequestHeader(value = "X-User-Role", required = false) String roles
    )throws Exception {
        requireAdmin(roles);
        return ResponseEntity.ok(userService.suspendUser(id));
    }

    @PatchMapping("/{userId}/activate")
    public ResponseEntity<UserResponse> activateUser(
            @PathVariable("userId") Long id,
            @RequestHeader(value = "X-User-Role", required = false) String roles
    )throws Exception {
        requireAdmin(roles);
        return ResponseEntity.ok(userService.activateUser(id));
    }

    @DeleteMapping("/{userId}/delete")
    public ResponseEntity<UserResponse> deleteUser(
            @PathVariable("userId") Long id,
            @RequestHeader(value = "X-User-Role", required = false) String roles
    )throws Exception {
        requireAdmin(roles);
        return ResponseEntity.ok(userService.deleteUser(id));
    }

    private void requireAdmin(String roles) {
        boolean isAdmin = roles != null && Arrays.stream(roles.split(","))
                .map(String::trim)
                .anyMatch("ROLE_ADMIN"::equals);
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }





}
