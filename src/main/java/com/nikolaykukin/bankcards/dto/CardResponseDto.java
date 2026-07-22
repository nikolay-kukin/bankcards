package com.nikolaykukin.bankcards.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class CardResponseDto {
    private Long id;
    private String maskedNumber;
    private String ownerName;
    private String expiryDate;
    private CardStatus status;
    private BigDecimal balance;
    private boolean blockRequested;
}

