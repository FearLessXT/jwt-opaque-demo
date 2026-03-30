package com.example.jwt_opaque.service;

import com.example.jwt_opaque.config.PasswordEncode;
import com.example.jwt_opaque.dao.UserDao;
import com.example.jwt_opaque.dto.UserRegisterRequest;
import com.example.jwt_opaque.model.UserEntity;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<UserEntity> registerUser(UserRegisterRequest userRegisterRequest) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(userRegisterRequest.username());
        userEntity.setPassword(passwordEncoder.encode(userRegisterRequest.password()));
        userEntity.setRole(userRegisterRequest.role());
        return userDao
                .insert(userEntity)
                .doOnError(Throwable::printStackTrace);

    }
}
