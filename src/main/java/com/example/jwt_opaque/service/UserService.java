package com.example.jwt_opaque.service;

import com.example.jwt_opaque.dto.UserRegisterRequest;
import com.example.jwt_opaque.model.UserEntity;
import reactor.core.publisher.Mono;

public interface UserService {
    Mono<UserEntity> registerUser(UserRegisterRequest userRegisterRequest);
}
