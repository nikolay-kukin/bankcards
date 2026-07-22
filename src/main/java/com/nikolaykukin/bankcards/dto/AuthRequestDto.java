package com.nikolaykukin.bankcards.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AuthRequestDto {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

}

