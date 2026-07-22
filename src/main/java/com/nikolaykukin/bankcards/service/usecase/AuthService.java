package com.nikolaykukin.bankcards.service.usecase;

import com.nikolaykukin.bankcards.dto.AuthRequestDto;
import com.nikolaykukin.bankcards.dto.AuthResponseDto;

public interface AuthService {

    AuthResponseDto authenticate(AuthRequestDto request);
}

