package com.nikolaykukin.bankcards.service;

import com.nikolaykukin.bankcards.dto.UserCreateRequestDto;
import com.nikolaykukin.bankcards.dto.UserRole;
import com.nikolaykukin.bankcards.entity.UserEntity;
import com.nikolaykukin.bankcards.repository.UserRepository;
import com.nikolaykukin.bankcards.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    private final UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder);

    @Test
    void createUser_throws_whenUsernameExists() {
        UserCreateRequestDto req = new UserCreateRequestDto();
        req.setUsername("alice");
        req.setPassword("p");
        req.setFullName("Alice");
        req.setRole(UserRole.USER);

        when(userRepository.existsByUsername("alice")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.createUser(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_savesHashedPassword_andReturnsDto() {
        UserCreateRequestDto req = new UserCreateRequestDto();
        req.setUsername("alice");
        req.setPassword("p");
        req.setFullName("Alice");
        req.setRole(UserRole.USER);

        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(passwordEncoder.encode("p")).thenReturn("hashed");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> {
            UserEntity u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        var dto = service.createUser(req);

        assertEquals(1L, dto.getId());
        assertEquals("alice", dto.getUsername());
        assertEquals("Alice", dto.getFullName());
        assertEquals(UserRole.USER, dto.getRole());

        verify(passwordEncoder).encode("p");
        verify(userRepository).save(any(UserEntity.class));
    }
}

