package com.example.jwt_opaque.dto;

public record UserRegisterResponse(
        String userId,
        String username,
        String role,
        String status
) {
}
