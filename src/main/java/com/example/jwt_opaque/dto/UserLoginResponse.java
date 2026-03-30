package com.example.jwt_opaque.dto;

public record UserLoginResponse(
        String token,
        String status
) {
}
