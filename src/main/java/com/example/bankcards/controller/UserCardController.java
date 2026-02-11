package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponseDto;
import com.example.bankcards.dto.CardSearchRequestDto;
import com.example.bankcards.dto.PageResponseDto;
import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@PreAuthorize("hasRole('USER')")
public class UserCardController {

    private final CardService cardService;

    public UserCardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public ResponseEntity<PageResponseDto<CardResponseDto>> getMyCards(CardSearchRequestDto search,
                                                                       @RequestParam(defaultValue = "0") int page,
                                                                       @RequestParam(defaultValue = "20") int size) {
        PageResponseDto<CardResponseDto> result = cardService.searchCardsForCurrentUser(search, page, size);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<CardResponseDto> getMyCard(@PathVariable Long cardId) {
        CardResponseDto card = cardService.getCardByIdForCurrentUser(cardId);
        return ResponseEntity.ok(card);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transferBetweenOwnCards(@Valid @RequestBody TransferRequestDto request) {
        cardService.transferBetweenOwnCards(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{cardId}/block-request")
    public ResponseEntity<Void> requestBlock(@PathVariable Long cardId) {
        cardService.requestBlockForCurrentUser(cardId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}

