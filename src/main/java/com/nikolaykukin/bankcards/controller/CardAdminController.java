package com.nikolaykukin.bankcards.controller;

import com.nikolaykukin.bankcards.dto.*;
import com.nikolaykukin.bankcards.service.usecase.CardService;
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
 * REST-контроллер для управления банковскими картами (роль ADMIN).
 */
@RestController
@RequestMapping("/api/admin/cards")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Cards", description = "Управление картами (роль ADMIN)")
@SecurityRequirement(name = "bearerAuth", scopes = "ADMIN")
public class CardAdminController {

    /**
     * Логгер для отслеживания действий администратора с картами.
     */
    private static final Logger log = LoggerFactory.getLogger(CardAdminController.class);

    private final CardService cardService;

    public CardAdminController(CardService cardService) {
        this.cardService = cardService;
    }

    /**
     * Создать новую банковскую карту.
     */
    @PostMapping
    @Operation(summary = "Создать банковскую карту")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Карта создана",
                    content = @Content(schema = @Schema(implementation = CardResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Неавторизован"),
            @ApiResponse(responseCode = "403", description = "Нет прав")
    })
    public ResponseEntity<CardResponseDto> createCard(@Valid @RequestBody CardCreateRequestDto request) {
        log.info("Admin creating card for userId: {}", request.getUserId());
        CardResponseDto created = cardService.createCard(request);
        log.info("Card created with id: {}", created.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Получить карту по ID.
     */
    @GetMapping("/{cardId}")
    @Operation(summary = "Получить карту по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карта найдена",
                    content = @Content(schema = @Schema(implementation = CardResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Карта не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<CardResponseDto> getCard(@PathVariable Long cardId) {
        log.info("Admin fetching card with id: {}", cardId);
        CardResponseDto card = cardService.getCardByIdForAdmin(cardId);
        log.info("Card found: {}", card.getId());
        return ResponseEntity.ok(card);
    }

    /**
     * Поиск и пагинация по всем картам.
     */
    @GetMapping
    @Operation(summary = "Поиск и пагинация по всем картам")
    @Parameters({
            @Parameter(name = "last4", description = "Последние 4 цифры номера карты", in = ParameterIn.QUERY, schema = @Schema(type = "string")),
            @Parameter(name = "status", description = "Статус карты", in = ParameterIn.QUERY, schema = @Schema(implementation = CardStatus.class)),
            @Parameter(name = "ownerName", description = "Имя владельца", in = ParameterIn.QUERY, schema = @Schema(type = "string")),
            @Parameter(name = "blockRequested", description = "Фильтр по запросу блокировки от пользователя", in = ParameterIn.QUERY, schema = @Schema(type = "boolean")),
            @Parameter(name = "page", description = "Номер страницы", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "0", minimum = "0")),
            @Parameter(name = "size", description = "Размер страницы", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "20", minimum = "1", maximum = "100"))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список карт",
                    content = @Content(schema = @Schema(implementation = CardResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Неавторизован"),
            @ApiResponse(responseCode = "403", description = "Нет прав")
    })
    public ResponseEntity<PageResponseDto<CardResponseDto>> searchCards(
            CardSearchRequestDto search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Admin searching cards with filters: last4={}, status={}, ownerName={}, blockRequested={}, page={}, size={}",
                search.getLast4(), search.getStatus(), search.getOwnerName(), search.getBlockRequested(), page, size);
        PageResponseDto<CardResponseDto> result = cardService.searchCardsForAdmin(search, page, size);
        log.info("Found {} cards, total elements: {}", result.getContent().size(), result.getTotalElements());
        return ResponseEntity.ok(result);
    }

    /**
     * Изменить статус карты.
     */
    @PutMapping("/{cardId}/status")
    @Operation(summary = "Изменить статус карты (активация/блокировка/истечение)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статус обновлён",
                    content = @Content(schema = @Schema(implementation = CardResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Некорректный статус",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Карта не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<CardResponseDto> updateStatus(@PathVariable Long cardId,
                                                        @Valid @RequestBody CardStatusUpdateRequestDto request) {
        log.info("Admin updating status of card {} to {}", cardId, request.getStatus());
        CardResponseDto updated = cardService.updateStatus(cardId, request);
        log.info("Card {} status updated to {}", updated.getId(), updated.getStatus());
        return ResponseEntity.ok(updated);
    }

    /**
     * Удалить карту по ID.
     */
    @DeleteMapping("/{cardId}")
    @Operation(summary = "Удалить карту")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Карта удалена"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<Void> deleteCard(@PathVariable Long cardId) {
        log.info("Admin deleting card with id: {}", cardId);
        cardService.deleteCard(cardId);
        log.info("Card {} deleted", cardId);
        return ResponseEntity.noContent().build();
    }
}