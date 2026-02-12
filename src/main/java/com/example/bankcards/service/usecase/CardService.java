package com.example.bankcards.service.usecase;

import com.example.bankcards.dto.CardCreateRequestDto;
import com.example.bankcards.dto.CardResponseDto;
import com.example.bankcards.dto.CardSearchRequestDto;
import com.example.bankcards.dto.CardStatusUpdateRequestDto;
import com.example.bankcards.dto.PageResponseDto;
import com.example.bankcards.dto.TransferRequestDto;

public interface CardService {

    CardResponseDto createCard(CardCreateRequestDto request);

    CardResponseDto getCardByIdForAdmin(Long cardId);

    CardResponseDto getCardByIdForCurrentUser(Long cardId);

    PageResponseDto<CardResponseDto> searchCardsForAdmin(CardSearchRequestDto search, int page, int size);

    PageResponseDto<CardResponseDto> searchCardsForCurrentUser(CardSearchRequestDto search, int page, int size);

    CardResponseDto updateStatus(Long cardId, CardStatusUpdateRequestDto request);

    void deleteCard(Long cardId);

    void transferBetweenOwnCards(TransferRequestDto request);

    void requestBlockForCurrentUser(Long cardId);
}

