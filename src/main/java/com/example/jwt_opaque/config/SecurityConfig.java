package com.example.jwt_opaque.config;

import com.example.jwt_opaque.dao.UserDao;
import com.example.jwt_opaque.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import reactor.core.publisher.Mono;

import java.util.List;

import static reactor.netty.http.HttpConnectionLiveness.log;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
@SuppressWarnings("all")
public class SecurityConfig {

    private final JwtUtils jwtUtils;

    private final UserDao userDao;

    private final PasswordEncoder passwordEncoder;

    @Bean
    public ReactiveAuthenticationManager reactiveAuthenticationManager() {
        UserDetailsRepositoryReactiveAuthenticationManager manager = new UserDetailsRepositoryReactiveAuthenticationManager(reactiveUserDetailsService());
        manager.setPasswordEncoder(passwordEncoder);
        return manager;
    }

    @Bean
    public ReactiveUserDetailsService reactiveUserDetailsService() {
        return username -> userDao.findByUsername(username)
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.getPassword())
                        .roles(user.getRole())
                        .build())
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found: " + username)));
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .authorizeExchange(
                        exchanges -> exchanges.pathMatchers("/auth/**").permitAll().anyExchange().authenticated())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .addFilterAt(authenticationWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    @Bean
    public AuthenticationWebFilter authenticationWebFilter() {
        AuthenticationWebFilter filter = new AuthenticationWebFilter(jwtAuthenticationManager());
        filter.setServerAuthenticationConverter(serverAuthenticationConverter());
        filter.setSecurityContextRepository(NoOpServerSecurityContextRepository.getInstance());
        return filter;
    }

    private ReactiveAuthenticationManager jwtAuthenticationManager() {
        return authentication -> {
            String token = authentication.getCredentials().toString();

            log.info(">>> Token received: {}", token);

            String username;
            try {
                username = jwtUtils.extractUsername(token);
                log.info(">>> Extracted username: {}", username);
            } catch (Exception e) {
                log.error(">>> Failed to extract username: {}", e.getMessage());
                return Mono.error(new BadCredentialsException("Invalid JWT token"));
            }

            if (username == null || !jwtUtils.isValidToken(token, username)) {
                log.warn(">>> Token invalid for username: {}", username);
                return Mono.error(new BadCredentialsException("Invalid JWT token"));
            }

            return userDao.findByUsername(username)
                    .doOnNext(user -> log.info(">>> User found: {}", user.getUsername()))
                    .map(user -> (Authentication) new UsernamePasswordAuthenticationToken(
                            username,
                            token,
                            List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
                    ))
                    .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found")));
        };
    }

    @Bean
    public ServerAuthenticationConverter serverAuthenticationConverter() {
        return exchange -> Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .filter(authHeader -> authHeader.startsWith("Bearer "))
                .map(authHeader -> authHeader.substring(7))
                .map(token -> new UsernamePasswordAuthenticationToken(null, token));
    }
}
