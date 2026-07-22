package com.nikolaykukin.bankcards.service.usecase;

import com.nikolaykukin.bankcards.dto.PageResponseDto;
import com.nikolaykukin.bankcards.dto.UserCreateRequestDto;
import com.nikolaykukin.bankcards.dto.UserResponseDto;

public interface UserService {

    UserResponseDto createUser(UserCreateRequestDto request);

    UserResponseDto getUserById(Long userId);

    PageResponseDto<UserResponseDto> getAllUsers(int page, int size);

    void deleteUser(Long userId);
}

