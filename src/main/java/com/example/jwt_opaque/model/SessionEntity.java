package com.example.jwt_opaque.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document
@Getter
@Setter
public class SessionEntity {
    @Id
    private String id;
    private String username;
    private Instant expiration;
}
