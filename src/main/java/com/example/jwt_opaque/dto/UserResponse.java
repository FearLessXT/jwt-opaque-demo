package com.example.jwt_opaque.dto;

public record UserResponse(
        String userId,
        String username,
        String role,
        String status
) {
}
