package com.example.jwt_opaque.controller;

import com.example.jwt_opaque.dao.UserDao;
import com.example.jwt_opaque.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserDao userDao;

    @GetMapping
    public Mono<UserResponse> getUser(@RequestParam String userId) {
        return userDao
                .findUserById(userId)
                .map(user -> new UserResponse(user.userId(), user.username(), user.role(), user.status()))
                .switchIfEmpty(Mono.error(new RuntimeException("User not found with id: " + userId)))
                .doOnError(ex -> log.error("Could not find user with id {}", userId, ex));
    }
}
