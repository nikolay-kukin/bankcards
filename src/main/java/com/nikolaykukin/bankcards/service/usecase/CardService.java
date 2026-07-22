package com.nikolaykukin.bankcards.service.usecase;

import com.nikolaykukin.bankcards.dto.CardCreateRequestDto;
import com.nikolaykukin.bankcards.dto.CardResponseDto;
import com.nikolaykukin.bankcards.dto.CardSearchRequestDto;
import com.nikolaykukin.bankcards.dto.CardStatusUpdateRequestDto;
import com.nikolaykukin.bankcards.dto.PageResponseDto;
import com.nikolaykukin.bankcards.dto.TransferRequestDto;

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

