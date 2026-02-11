package com.example.bankcards.controller;

import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserCardController.class)
@Import(TestSecurityConfig.class)
class UserCardControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    CardService cardService;

    @Test
    void requestBlock_returns401_whenAnonymous() throws Exception {
        mockMvc.perform(post("/api/cards/10/block-request"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void requestBlock_returns204_whenUser() throws Exception {
        mockMvc.perform(post("/api/cards/10/block-request"))
                .andExpect(status().isNoContent());

        verify(cardService).requestBlockForCurrentUser(10L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void requestBlock_returns403_whenAdmin() throws Exception {
        mockMvc.perform(post("/api/cards/10/block-request"))
                .andExpect(status().isForbidden());
    }
}

