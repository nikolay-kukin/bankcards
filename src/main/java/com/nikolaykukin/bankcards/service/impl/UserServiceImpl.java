package com.nikolaykukin.bankcards.service.impl;

import com.nikolaykukin.bankcards.dto.PageResponseDto;
import com.nikolaykukin.bankcards.dto.UserCreateRequestDto;
import com.nikolaykukin.bankcards.dto.UserResponseDto;
import com.nikolaykukin.bankcards.entity.UserEntity;
import com.nikolaykukin.bankcards.entity.UserRole;
import com.nikolaykukin.bankcards.exception.NotFoundException;
import com.nikolaykukin.bankcards.repository.UserRepository;
import com.nikolaykukin.bankcards.service.usecase.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponseDto createUser(UserCreateRequestDto request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalStateException("Username already exists");
        }
        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(UserRole.valueOf(request.getRole().name()));
        UserEntity saved = userRepository.save(user);
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<UserResponseDto> getAllUsers(int page, int size) {
        Page<UserEntity> p = userRepository.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
        List<UserResponseDto> content = p.getContent().stream().map(this::toDto).toList();
        PageResponseDto<UserResponseDto> dto = new PageResponseDto<>();
        dto.setContent(content);
        dto.setPage(p.getNumber());
        dto.setSize(p.getSize());
        dto.setTotalElements(p.getTotalElements());
        dto.setTotalPages(p.getTotalPages());
        return dto;
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found");
        }
        userRepository.deleteById(userId);
    }

    private UserResponseDto toDto(UserEntity user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setRole(com.nikolaykukin.bankcards.dto.UserRole.valueOf(user.getRole().name()));
        return dto;
    }
}

