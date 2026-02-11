package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;

public class CardStatusUpdateRequestDto {

    @NotNull
    private CardStatus status;

    public CardStatus getStatus() {
        return status;
    }

    public void setStatus(CardStatus status) {
        this.status = status;
    }
}

