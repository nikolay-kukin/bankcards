package com.nikolaykukin.bankcards.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserResponseDto {
    private Long id;
    private String username;
    private String fullName;
    private UserRole role;
}

