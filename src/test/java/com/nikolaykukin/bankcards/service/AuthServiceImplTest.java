package com.nikolaykukin.bankcards.service;

import com.nikolaykukin.bankcards.dto.AuthRequestDto;
import com.nikolaykukin.bankcards.entity.UserEntity;
import com.nikolaykukin.bankcards.entity.UserRole;
import com.nikolaykukin.bankcards.repository.UserRepository;
import com.nikolaykukin.bankcards.security.JwtTokenProvider;
import com.nikolaykukin.bankcards.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final JwtTokenProvider tokenProvider = mock(JwtTokenProvider.class);

    private final AuthServiceImpl service = new AuthServiceImpl(authenticationManager, userRepository, tokenProvider);

    @Test
    void authenticate_returnsToken_whenCredentialsOk() {
        AuthRequestDto req = new AuthRequestDto();
        req.setUsername("admin");
        req.setPassword("admin");

        when(authenticationManager.authenticate(any())).thenReturn(
                new UsernamePasswordAuthenticationToken("admin", null, java.util.List.of())
        );

        UserEntity u = new UserEntity();
        u.setId(1L);
        u.setUsername("admin");
        u.setPasswordHash("hash");
        u.setFullName("Administrator");
        u.setRole(UserRole.ADMIN);

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(u));
        when(tokenProvider.createToken("admin", "ADMIN")).thenReturn("jwt");

        var res = service.authenticate(req);

        assertEquals("jwt", res.getAccessToken());
        assertEquals("Bearer", res.getTokenType());
    }

    @Test
    void authenticate_throwsBadCredentials_whenAuthManagerRejects() {
        AuthRequestDto req = new AuthRequestDto();
        req.setUsername("x");
        req.setPassword("y");

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("bad"));

        assertThrows(BadCredentialsException.class, () -> service.authenticate(req));
    }
}

