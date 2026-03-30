package com.example.jwt_opaque.dto;

public record UserLoginRequest(
        String username,
        String password
) {
}
