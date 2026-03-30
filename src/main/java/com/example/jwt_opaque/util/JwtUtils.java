package com.example.jwt_opaque.util;

import com.example.jwt_opaque.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
@SuppressWarnings("all")
@RequiredArgsConstructor
public class JwtUtils {

    private final JwtConfig jwtConfig;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtConfig.getSecretKey().getBytes());
    }

    public String generateToken(String username) {
        return tokenBuilder(username, jwtConfig.getAccessTokenExpiration());
    }

    public String getRefreshToken(String username) {
        return tokenBuilder(username, jwtConfig.getRefreshTokenExpiration());
    }

    public String tokenBuilder(String username, long expiration) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    public boolean isValidToken(String token, String username) {
        if (username != null && username.equals(extractClaims(token).getSubject()) && !isTokenExpired(token)) {
            return true;
        }
        return false;
    }
}
