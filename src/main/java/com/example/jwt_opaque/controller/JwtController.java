package com.example.jwt_opaque.controller;

import com.example.jwt_opaque.dao.UserDao;
import com.example.jwt_opaque.dto.*;
import com.example.jwt_opaque.model.UserEntity;
import com.example.jwt_opaque.service.UserService;
import com.example.jwt_opaque.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@SuppressWarnings("all")
public class JwtController {
    private final JwtUtils jwtUtils;
    private final UserDao userDao;
    private final UserService userService;

    @PostMapping("/login")
    public Mono<UserLoginResponse> login(@RequestBody UserLoginRequest userLoginRequest) {
        return userDao
                .findByUsername(userLoginRequest.username())
                .filter(user -> new BCryptPasswordEncoder().matches(userLoginRequest.password(), user.getPassword()))
                .map(user -> jwtUtils.generateToken(user.getUsername()))
                .doOnSuccess(token -> log.info("User login success"))
                .map(token -> new UserLoginResponse(token, "success"))
                .switchIfEmpty(Mono.error(new Exception("Invalid Username or Password")));
    }

    @PostMapping("/register")
    public Mono<UserRegisterResponse> register(@RequestBody UserRegisterRequest userRegisterRequest) {
        return userService.registerUser(userRegisterRequest)
                .map(user -> new UserRegisterResponse(user.getId(),user.getUsername(), user.getRole(), "success"))
                .doOnSuccess(response -> log.info("User register success"));
    }
}
