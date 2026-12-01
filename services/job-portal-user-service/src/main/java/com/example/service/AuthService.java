package com.example.service;


import com.example.payload.AuthResponse;
import com.example.payload.LoginRequest;
import com.example.payload.SignupRequest;

public interface AuthService {

    AuthResponse signup(SignupRequest req) throws Exception;

    AuthResponse login(LoginRequest req) throws Exception;


}
