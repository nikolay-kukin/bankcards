package com.nikolaykukin.bankcards.controller;

import com.nikolaykukin.bankcards.dto.AuthRequestDto;
import com.nikolaykukin.bankcards.dto.AuthResponseDto;
import com.nikolaykukin.bankcards.dto.ErrorResponseDto;
import com.nikolaykukin.bankcards.service.usecase.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для аутентификации пользователей и получения JWT токена.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Аутентификация и получение JWT токена")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Вход пользователя и получение JWT токена.
     */
    @PostMapping("/login")
    @Operation(summary = "Вход и получение JWT токена")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешная аутентификация",
                    content = @Content(schema = @Schema(implementation = AuthResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Неверный логин или пароль",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthRequestDto request) {
        log.info("Login attempt for user: {}", request.getUsername());
        AuthResponseDto token = authService.authenticate(request);
        log.info("User '{}' successfully authenticated", request.getUsername());
        return ResponseEntity.status(HttpStatus.OK).body(token);
    }
}