package com.example.jwt_opaque.dao;

import com.example.jwt_opaque.model.SessionEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface SessionDao extends ReactiveMongoRepository<SessionEntity, String> {
    Mono<SessionEntity> findByUsername(String username);
    Mono<SessionEntity> findByIdAndExpirationAfter(String id, Instant now);
}
