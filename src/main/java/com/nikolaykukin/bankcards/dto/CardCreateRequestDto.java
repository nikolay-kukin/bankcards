package com.nikolaykukin.bankcards.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Setter
@Getter
public class CardCreateRequestDto {

    @NotBlank
    @Size(min = 16, max = 19)
    private String cardNumber;

    @NotBlank
    private String ownerName;

    @NotNull
    @Future
    private LocalDate expiryDate;

    @NotNull
    @PositiveOrZero
    private BigDecimal initialBalance;

    @NotNull
    private Long userId;

}

