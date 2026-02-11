package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateRequestDto;
import com.example.bankcards.dto.CardResponseDto;
import com.example.bankcards.dto.CardSearchRequestDto;
import com.example.bankcards.dto.CardStatusUpdateRequestDto;
import com.example.bankcards.dto.PageResponseDto;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/cards")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCardController {

    private final CardService cardService;

    public AdminCardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    public ResponseEntity<CardResponseDto> createCard(@Valid @RequestBody CardCreateRequestDto request) {
        CardResponseDto created = cardService.createCard(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<CardResponseDto> getCard(@PathVariable Long cardId) {
        CardResponseDto card = cardService.getCardByIdForAdmin(cardId);
        return ResponseEntity.ok(card);
    }

    @GetMapping
    public ResponseEntity<PageResponseDto<CardResponseDto>> searchCards(
            CardSearchRequestDto search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponseDto<CardResponseDto> result = cardService.searchCardsForAdmin(search, page, size);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{cardId}/status")
    public ResponseEntity<CardResponseDto> updateStatus(@PathVariable Long cardId,
                                                        @Valid @RequestBody CardStatusUpdateRequestDto request) {
        CardResponseDto updated = cardService.updateStatus(cardId, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long cardId) {
        cardService.deleteCard(cardId);
        return ResponseEntity.noContent().build();
    }
}

