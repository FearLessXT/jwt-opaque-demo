package com.example.jwt_opaque.dto;

public record UserRegisterRequest(
        String username,
        String password,
        String role
) {
}
