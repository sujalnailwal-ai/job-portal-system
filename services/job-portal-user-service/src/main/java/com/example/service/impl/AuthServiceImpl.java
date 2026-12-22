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
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_SECONDS = 300;

    private final Map<String, FailedAttempt> failedAttempts = new ConcurrentHashMap<>();

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public AuthResponse signup(SignupRequest req) throws Exception{
        String normalizedEmail = normalizeEmail(req.getEmail());
        if(userRepository.existsByEmailIgnoreCase(normalizedEmail)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }

        if(req.getRole()== UserRole.ROLE_ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot register as role ADMIN");
        }

        User user = User.builder()
                .fullName(req.getFullName())
                .email(normalizedEmail)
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
        String normalizedEmail = normalizeEmail(req.getEmail());
        Authentication authentication = authenticate(normalizedEmail, req.getPassword());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (user.getUserStatus() != UserStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Account is " + user.getUserStatus().name().toLowerCase());
        }

        String jwt = jwtProvider.generateToken(authentication, user.getId());
        user.setLastLogin(LocalDateTime.now());

        userRepository.save(user);

        AuthResponse response = new AuthResponse();
        response.setTitle("Welcome back-- " + user.getFullName());
        response.setMessage("Login Successfully");
        response.setJwt(jwt);
        response.setUser(UserMapper.toDTO(user));

        return response;

    }

    private Authentication authenticate(String email, String password) throws Exception {
        String key = normalizeEmail(email);
        checkRateLimit(key);

        UserDetails userDetails;
        try {
            userDetails = customUserDetailsService.loadUserByUsername(key);
        } catch (UsernameNotFoundException ex) {
            recordFailedAttempt(key);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            recordFailedAttempt(key);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        failedAttempts.remove(key);
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private void checkRateLimit(String key) {
        FailedAttempt attempt = failedAttempts.get(key);
        if (attempt != null && attempt.count >= MAX_FAILED_ATTEMPTS) {
            long elapsedSeconds = Instant.now().getEpochSecond() - attempt.lastAttemptEpochSeconds;
            if (elapsedSeconds < LOCKOUT_DURATION_SECONDS) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Too many failed login attempts. Please try again later."
                );
            }
            failedAttempts.remove(key);
        }
    }

    private void recordFailedAttempt(String key) {
        long now = Instant.now().getEpochSecond();
        failedAttempts.compute(key, (k, existing) -> {
            if (existing == null || (now - existing.lastAttemptEpochSeconds) >= LOCKOUT_DURATION_SECONDS) {
                return new FailedAttempt(1, now);
            }
            return new FailedAttempt(existing.count + 1, now);
        });
    }

    private record FailedAttempt(int count, long lastAttemptEpochSeconds) {}
}
