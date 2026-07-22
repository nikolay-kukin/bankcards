package com.nikolaykukin.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CardStatusUpdateRequestDto {
    @NotNull
    private CardStatus status;
}

