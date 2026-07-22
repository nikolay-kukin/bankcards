package com.nikolaykukin.bankcards.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CardSearchRequestDto {
    private String last4;
    private CardStatus status;
    private String ownerName;
    private Boolean blockRequested;
}

