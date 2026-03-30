package com.example.jwt_opaque.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
@Getter
@Setter
public class UserEntity {
    @Id
    private String id;
    private String username;
    private String password;
    private String role;
}
