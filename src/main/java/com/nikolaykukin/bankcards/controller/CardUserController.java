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
 * REST-контроллер для операций пользователя с собственными банковскими картами.
 * Доступен только для пользователей с ролью USER.
 */
@RestController
@RequestMapping("/api/cards")
@PreAuthorize("hasRole('USER')")
@Tag(name = "User Cards", description = "Операции пользователя с собственными картами (роль USER)")
@SecurityRequirement(name = "bearerAuth", scopes = "USER")
public class CardUserController {

    /**
     * Логгер для отслеживания действий пользователя с картами.
     */
    private static final Logger log = LoggerFactory.getLogger(CardUserController.class);

    private final CardService cardService;

    public CardUserController(CardService cardService) {
        this.cardService = cardService;
    }

    /**
     * Получить список собственных карт пользователя с фильтрацией и пагинацией.
     */
    @GetMapping
    @Operation(summary = "Получить собственные карты пользователя")
    @Parameters({
            @Parameter(name = "last4", description = "Последние 4 цифры номера карты", in = ParameterIn.QUERY, schema = @Schema(type = "string")),
            @Parameter(name = "status", description = "Статус карты", in = ParameterIn.QUERY, schema = @Schema(implementation = CardStatus.class)),
            @Parameter(name = "blockRequested", description = "Фильтр по собственному запросу блокировки", in = ParameterIn.QUERY, schema = @Schema(type = "boolean")),
            @Parameter(name = "page", description = "Номер страницы", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "0", minimum = "0")),
            @Parameter(name = "size", description = "Размер страницы", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "20", minimum = "1", maximum = "100"))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список карт пользователя",
                    content = @Content(schema = @Schema(implementation = CardResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Неавторизован")
    })
    public ResponseEntity<PageResponseDto<CardResponseDto>> getMyCards(
            CardSearchRequestDto search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("User fetching own cards, page: {}, size: {}", page, size);
        PageResponseDto<CardResponseDto> result = cardService.searchCardsForCurrentUser(search, page, size);
        log.info("User found {} own cards, total elements: {}", result.getContent().size(), result.getTotalElements());
        return ResponseEntity.ok(result);
    }

    /**
     * Получить детальную информацию о своей карте по ID.
     */
    @GetMapping("/{cardId}")
    @Operation(summary = "Получить детальную информацию о своей карте")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карта найдена",
                    content = @Content(schema = @Schema(implementation = CardResponseDto.class))),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён (карта не принадлежит пользователю)",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Карта не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<CardResponseDto> getMyCard(@PathVariable Long cardId) {
        log.info("User fetching own card with id: {}", cardId);
        CardResponseDto card = cardService.getCardByIdForCurrentUser(cardId);
        log.info("Card {} found and belongs to user", card.getId());
        return ResponseEntity.ok(card);
    }

    /**
     * Перевод между собственными картами пользователя.
     */
    @PostMapping("/transfer")
    @Operation(summary = "Перевод между собственными картами пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Перевод выполнен"),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос (недостаточно средств, одинаковые карты и т.д.)",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён (карты не принадлежат одному пользователю)",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Одна из карт не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<Void> transferBetweenOwnCards(@Valid @RequestBody TransferRequestDto request) {
        log.info("User transferring from card {} to card {}, amount: {}",
                request.getFromCardId(), request.getToCardId(), request.getAmount());
        cardService.transferBetweenOwnCards(request);
        log.info("Transfer completed successfully");
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Запросить блокировку своей карты.
     */
    @PostMapping("/{cardId}/block-request")
    @Operation(summary = "Запросить блокировку своей карты")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Запрос на блокировку принят"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён (карта не принадлежит пользователю)",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Карта не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<Void> requestBlock(@PathVariable Long cardId) {
        log.info("User requesting block of card {}", cardId);
        cardService.requestBlockForCurrentUser(cardId);
        log.info("Block request for card {} recorded", cardId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}