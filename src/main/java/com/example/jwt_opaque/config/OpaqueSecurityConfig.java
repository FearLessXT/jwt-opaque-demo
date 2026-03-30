package com.example.jwt_opaque.config;

import com.example.jwt_opaque.service.SessionService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class OpaqueSecurityConfig {

    private final SessionService sessionService;

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        return http
                .authorizeExchange(exchanges -> exchanges.pathMatchers("/auth/**").permitAll().anyExchange().authenticated())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .addFilterAt(authenticationWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    @Bean
    public AuthenticationWebFilter authenticationWebFilter() {
        AuthenticationWebFilter filter = new AuthenticationWebFilter(new ReactiveAuthenticationManager() {
            @Override
            public Mono<@NonNull Authentication> authenticate(@NonNull Authentication authentication) {
                String token = Objects.requireNonNull(authentication.getCredentials()).toString();
                return sessionService.validateToken(token)
                        .filter(isValid -> isValid)
                        .map(isValid -> authentication)
                        .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid Token")));
            }
        });

        filter.setServerAuthenticationConverter(authenticationConverter());
        return filter;
    }

    @Bean
    public ServerAuthenticationConverter authenticationConverter() {
        return exchange ->
                Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .filter(authHeader -> authHeader.startsWith("Bearer "))
                .map(authHeader -> authHeader.substring(7))
                .map(token -> new UsernamePasswordAuthenticationToken(null, token));
    }
}
