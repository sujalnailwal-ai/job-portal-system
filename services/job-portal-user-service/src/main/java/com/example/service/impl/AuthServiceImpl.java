package com.example.service.impl;

import com.example.domain.UserRole;
import com.example.domain.UserStatus;
import com.example.mapper.UserMapper;
import com.example.model.User;
import com.example.payload.AuthResponse;
import com.example.payload.LoginRequest;
import com.example.payload.SignupRequest;
import com.example.repository.UserRepository;
import com.example.security.CustomUserDetailsService;
import com.example.security.JwtProvider;
import com.example.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public AuthResponse signup(SignupRequest req) throws Exception{
        if(userRepository.existsByEmail(req.getEmail())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }

        if(req.getRole()== UserRole.ROLE_ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot register as role ADMIN");
        }

        User user = User.builder()
                .fullName(req.getFullName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .userRole(req.getRole())
                .password(passwordEncoder.encode(req.getPassword()))
                .lastLogin(LocalDateTime.now())
                .userStatus(UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                savedUser.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority(savedUser.getUserRole().name()))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtProvider.generateToken(authentication,savedUser.getId());

        AuthResponse response = new AuthResponse();
        response.setTitle("Welcome " + savedUser.getFullName());
        response.setMessage("Registered Successfully");
        response.setJwt(jwt);
        response.setUser(UserMapper.toDTO(savedUser));

        return response;

    }

    @Override
    public AuthResponse login(LoginRequest req) throws Exception {
        Authentication authentication = authenticate(req.getEmail(),req.getPassword());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(req.getEmail());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (user.getUserStatus() != UserStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Account is " + user.getUserStatus().name().toLowerCase());
        }

        String jwt = jwtProvider.generateToken(authentication,user.getId());
        user.setLastLogin(LocalDateTime.now());

        userRepository.save(user);

        AuthResponse response = new AuthResponse();
        response.setTitle("Welcome back-- " + user.getFullName());
        response.setMessage("Login Successfully");
        response.setJwt(jwt);
        response.setUser(UserMapper.toDTO(user));
        
        return response;

    }

    private Authentication authenticate(String email,String password) throws Exception{

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

        if(!passwordEncoder.matches(password, userDetails.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid password");
        }

        return new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());

    }
}
