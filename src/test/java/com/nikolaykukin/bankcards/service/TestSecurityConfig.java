package com.nikolaykukin.bankcards.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Тестовая конфигурация безопасности для unit/integration тестов.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class TestSecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(TestSecurityConfig.class);

    /**
     * SecurityFilterChain для тестовой среды.
     */
    @Bean
    SecurityFilterChain testChain(HttpSecurity http) throws Exception {
        log.debug("Настройка тестовой SecurityFilterChain");
        http.csrf(AbstractHttpConfigurer::disable);

        http.anonymous(AbstractHttpConfigurer::disable);

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/cards/**").hasRole("USER")
                .anyRequest().authenticated()
        );

        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) ->
                        res.sendError(401))
                .accessDeniedHandler((req, res, e) ->
                        res.sendError(403))
        );

        log.debug("Тестовая SecurityFilterChain настроена");
        return http.build();
    }
}