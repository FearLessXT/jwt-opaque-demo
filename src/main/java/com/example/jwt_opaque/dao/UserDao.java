package com.example.jwt_opaque.dao;

import com.example.jwt_opaque.dto.UserResponse;
import com.example.jwt_opaque.model.UserEntity;
import lombok.NonNull;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface UserDao extends ReactiveMongoRepository<@NonNull UserEntity, @NonNull String> {
    Mono<@NonNull UserEntity> findByUsername(String username);

    Mono<UserResponse> findUserById(String userId);
}
