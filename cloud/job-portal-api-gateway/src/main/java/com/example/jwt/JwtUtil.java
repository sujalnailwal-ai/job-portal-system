package com.example.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtUtil {
    private final SecretKey secretKey;

    public JwtUtil(
            @Value("${jwt.secret:${JWT_SECRET:dev-only-jwt-secret-change-in-production-32-bytes}}") String secret
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims extractAllClaims(String token){
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token){
        return extractAllClaims(token).get("email",String.class);
    }

    public String extractAuthorities(String token){
        return extractAllClaims(token).get("authorities",String.class);
    }

    public Long extractUserId(String token){
        return extractAllClaims(token).get("userId",Long.class);
    }

    public boolean isTokenValid(String token){
        try{
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


}
