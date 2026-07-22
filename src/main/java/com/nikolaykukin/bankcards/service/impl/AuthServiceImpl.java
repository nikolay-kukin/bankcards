package com.nikolaykukin.bankcards.service.impl;

import com.nikolaykukin.bankcards.dto.AuthRequestDto;
import com.nikolaykukin.bankcards.dto.AuthResponseDto;
import com.nikolaykukin.bankcards.entity.UserEntity;
import com.nikolaykukin.bankcards.repository.UserRepository;
import com.nikolaykukin.bankcards.security.JwtTokenProvider;
import com.nikolaykukin.bankcards.service.usecase.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           UserRepository userRepository,
                           JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDto authenticate(AuthRequestDto request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            String username = auth.getName();
            UserEntity user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new BadCredentialsException("User not found"));
            String token = tokenProvider.createToken(username, user.getRole().name());
            return new AuthResponseDto(token);
        } catch (BadCredentialsException e) {
            throw e;
        }
    }
}

