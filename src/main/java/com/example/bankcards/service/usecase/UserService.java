package com.example.bankcards.service.usecase;

import com.example.bankcards.dto.PageResponseDto;
import com.example.bankcards.dto.UserCreateRequestDto;
import com.example.bankcards.dto.UserResponseDto;

public interface UserService {

    UserResponseDto createUser(UserCreateRequestDto request);

    UserResponseDto getUserById(Long userId);

    PageResponseDto<UserResponseDto> getAllUsers(int page, int size);

    void deleteUser(Long userId);
}

