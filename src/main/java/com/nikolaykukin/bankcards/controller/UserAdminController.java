package com.nikolaykukin.bankcards.controller;

import com.nikolaykukin.bankcards.dto.ErrorResponseDto;
import com.nikolaykukin.bankcards.dto.PageResponseDto;
import com.nikolaykukin.bankcards.dto.UserCreateRequestDto;
import com.nikolaykukin.bankcards.dto.UserResponseDto;
import com.nikolaykukin.bankcards.service.usecase.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST-контроллер для управления пользователями (роль ADMIN).
 * Позволяет создавать, просматривать, удалять пользователей и получать список с пагинацией.
 */
@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Users", description = "Управление пользователями (роль ADMIN)")
@SecurityRequirement(name = "bearerAuth", scopes = "ADMIN")
public class UserAdminController {

    /**
     * Логгер для отслеживания действий администратора с пользователями.
     */
    private static final Logger log = LoggerFactory.getLogger(UserAdminController.class);

    private final UserService userService;

    public UserAdminController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Создать нового пользователя.
     *
     * @param request данные нового пользователя
     * @return созданный пользователь
     */
    @PostMapping
    @Operation(summary = "Создать пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь создан",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserCreateRequestDto request) {
        log.info("Admin creating user with username: {}", request.getUsername());
        UserResponseDto created = userService.createUser(request);
        log.info("User created with id: {}", created.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Получить пользователя по ID.
     *
     * @param userId идентификатор пользователя
     * @return найденный пользователь
     */
    @GetMapping("/{userId}")
    @Operation(summary = "Получить пользователя по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long userId) {
        log.info("Admin fetching user with id: {}", userId);
        UserResponseDto user = userService.getUserById(userId);
        log.info("User found: {}", user.getUsername());
        return ResponseEntity.ok(user);
    }

    /**
     * Получить список пользователей с пагинацией.
     *
     * @param page номер страницы
     * @param size размер страницы
     * @return страница пользователей
     */
    @GetMapping
    @Operation(summary = "Получить список пользователей (с пагинацией)")
    @Parameters({
            @Parameter(name = "page", description = "Номер страницы", in = ParameterIn.QUERY,
                    schema = @Schema(type = "integer", defaultValue = "0", minimum = "0")),
            @Parameter(name = "size", description = "Размер страницы", in = ParameterIn.QUERY,
                    schema = @Schema(type = "integer", defaultValue = "20", minimum = "1", maximum = "100"))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список пользователей",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class)))
    })
    public ResponseEntity<PageResponseDto<UserResponseDto>> getUsers(@RequestParam(defaultValue = "0") int page,
                                                                     @RequestParam(defaultValue = "20") int size) {
        log.info("Admin fetching users, page: {}, size: {}", page, size);
        PageResponseDto<UserResponseDto> users = userService.getAllUsers(page, size);
        log.info("Found {} users, total elements: {}", users.getContent().size(), users.getTotalElements());
        return ResponseEntity.ok(users);
    }

    /**
     * Удалить пользователя по ID.
     *
     * @param userId идентификатор пользователя
     * @return пустой ответ
     */
    @DeleteMapping("/{userId}")
    @Operation(summary = "Удалить пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пользователь удалён"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        log.info("Admin deleting user with id: {}", userId);
        userService.deleteUser(userId);
        log.info("User {} deleted", userId);
        return ResponseEntity.noContent().build();
    }
}