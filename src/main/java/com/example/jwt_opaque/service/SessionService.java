package com.example.jwt_opaque.service;

import com.example.jwt_opaque.dao.SessionDao;
import com.example.jwt_opaque.model.SessionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final SessionDao sessionDao;

    public Mono<String> createSession(String username) {
        String token =  UUID.randomUUID().toString();
        SessionEntity session = new SessionEntity();

        session.setId(token);
        session.setUsername(username);
        session.setExpiration(Instant.now().plus(10, ChronoUnit.HOURS));

        return sessionDao.save(session).map(SessionEntity::getId);
    }

    public Mono<Boolean> validateToken(String token) {
        return sessionDao
                .findByIdAndExpirationAfter(token, Instant.now())
                .map(session -> true)
                .defaultIfEmpty(false);
    }

    public Mono<Void> invalidateToken(String token) {
        return sessionDao.deleteById(token);
    }
}
