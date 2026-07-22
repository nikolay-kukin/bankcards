package com.nikolaykukin.bankcards.controller;

import com.nikolaykukin.bankcards.service.usecase.CardService;
import com.nikolaykukin.bankcards.service.TestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CardUserController.class)
@Import(TestSecurityConfig.class)
class CardUserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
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