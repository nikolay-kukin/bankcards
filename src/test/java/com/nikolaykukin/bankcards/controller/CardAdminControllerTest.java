package com.nikolaykukin.bankcards.controller;

import com.nikolaykukin.bankcards.dto.CardResponseDto;
import com.nikolaykukin.bankcards.dto.PageResponseDto;
import com.nikolaykukin.bankcards.service.usecase.CardService;
import com.nikolaykukin.bankcards.service.TestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CardAdminController.class)
@Import(TestSecurityConfig.class)
class CardAdminControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CardService cardService;

    @Test
    void list_returns401_whenAnonymous() throws Exception {
        mockMvc.perform(get("/api/admin/cards"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void list_returns403_whenUser() throws Exception {
        mockMvc.perform(get("/api/admin/cards"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void list_returns200_whenAdmin() throws Exception {

        PageResponseDto<CardResponseDto> page = new PageResponseDto<>();
        page.setContent(List.of());
        page.setPage(0);
        page.setSize(20);
        page.setTotalElements(0);
        page.setTotalPages(0);

        when(cardService.searchCardsForAdmin(any(), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/api/admin/cards"))
                .andExpect(status().isOk());
    }
}