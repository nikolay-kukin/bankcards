package com.nikolaykukin.bankcards.service;

import com.nikolaykukin.bankcards.dto.CardSearchRequestDto;
import com.nikolaykukin.bankcards.dto.TransferRequestDto;
import com.nikolaykukin.bankcards.entity.CardEntity;
import com.nikolaykukin.bankcards.entity.CardStatus;
import com.nikolaykukin.bankcards.entity.UserEntity;
import com.nikolaykukin.bankcards.exception.ForbiddenOperationException;
import com.nikolaykukin.bankcards.exception.NotFoundException;
import com.nikolaykukin.bankcards.repository.CardRepository;
import com.nikolaykukin.bankcards.repository.UserRepository;
import com.nikolaykukin.bankcards.service.impl.CardServiceImpl;
import com.nikolaykukin.bankcards.util.CryptoUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardServiceImplTest {

    private final CardRepository cardRepository = mock(CardRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final CryptoUtil cryptoUtil = mock(CryptoUtil.class);

    private final CardServiceImpl service = new CardServiceImpl(cardRepository, userRepository, cryptoUtil);

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void transferBetweenOwnCards_throws_whenSameCard() {
        TransferRequestDto req = new TransferRequestDto();
        req.setFromCardId(1L);
        req.setToCardId(1L);
        req.setAmount(BigDecimal.ONE);

        assertThrows(IllegalStateException.class, () -> service.transferBetweenOwnCards(req));
    }

    @Test
    void transferBetweenOwnCards_throws_whenAmountNotPositive() {
        TransferRequestDto req = new TransferRequestDto();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(BigDecimal.ZERO);

        assertThrows(IllegalStateException.class, () -> service.transferBetweenOwnCards(req));
    }

    @Test
    void transferBetweenOwnCards_throws_whenCardNotFound() {
        setCurrentUser("alice");
        TransferRequestDto req = new TransferRequestDto();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(BigDecimal.ONE);

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.transferBetweenOwnCards(req));
    }

    @Test
    void transferBetweenOwnCards_throws_whenNotOwner() {
        setCurrentUser("alice");
        TransferRequestDto req = new TransferRequestDto();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(BigDecimal.ONE);

        CardEntity from = card("bob", CardStatus.ACTIVE, BigDecimal.TEN, LocalDate.now().plusDays(10));
        from.setId(1L);
        CardEntity to = card("alice", CardStatus.ACTIVE, BigDecimal.ZERO, LocalDate.now().plusDays(10));
        to.setId(2L);

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        assertThrows(ForbiddenOperationException.class, () -> service.transferBetweenOwnCards(req));
    }

    @Test
    void transferBetweenOwnCards_throws_whenInsufficientFunds() {
        setCurrentUser("alice");
        TransferRequestDto req = new TransferRequestDto();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(new BigDecimal("5.00"));

        CardEntity from = card("alice", CardStatus.ACTIVE, new BigDecimal("1.00"), LocalDate.now().plusDays(10));
        from.setId(1L);
        CardEntity to = card("alice", CardStatus.ACTIVE, BigDecimal.ZERO, LocalDate.now().plusDays(10));
        to.setId(2L);

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        assertThrows(IllegalStateException.class, () -> service.transferBetweenOwnCards(req));
    }

    @Test
    void transferBetweenOwnCards_updatesBalances_whenOk() {
        setCurrentUser("alice");
        TransferRequestDto req = new TransferRequestDto();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(new BigDecimal("5.00"));

        CardEntity from = card("alice", CardStatus.ACTIVE, new BigDecimal("10.00"), LocalDate.now().plusDays(10));
        from.setId(1L);
        CardEntity to = card("alice", CardStatus.ACTIVE, new BigDecimal("1.00"), LocalDate.now().plusDays(10));
        to.setId(2L);

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        service.transferBetweenOwnCards(req);

        assertEquals(new BigDecimal("5.00"), from.getBalance());
        assertEquals(new BigDecimal("6.00"), to.getBalance());
    }

    @Test
    void requestBlockForCurrentUser_setsFlag_whenOwner() {
        setCurrentUser("alice");
        CardEntity card = card("alice", CardStatus.ACTIVE, BigDecimal.ZERO, LocalDate.now().plusDays(10));
        card.setId(10L);
        card.setBlockRequested(false);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(card));

        service.requestBlockForCurrentUser(10L);

        assertTrue(card.isBlockRequested());
    }

    @Test
    void requestBlockForCurrentUser_throws_whenNotOwner() {
        setCurrentUser("alice");
        CardEntity card = card("bob", CardStatus.ACTIVE, BigDecimal.ZERO, LocalDate.now().plusDays(10));
        card.setId(10L);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(card));

        assertThrows(ForbiddenOperationException.class, () -> service.requestBlockForCurrentUser(10L));
    }

    @Test
    void searchCardsForCurrentUser_passesSpecificationToRepository() {
        setCurrentUser("alice");
        CardSearchRequestDto search = new CardSearchRequestDto();
        search.setLast4("1234");

        // just verify repository is invoked; spec internals are covered by integration tests if needed
        when(cardRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(org.springframework.data.domain.Page.empty());

        service.searchCardsForCurrentUser(search, 0, 20);

        verify(cardRepository).findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class));
    }

    private static void setCurrentUser(String username) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, null, java.util.List.of())
        );
    }

    private static CardEntity card(String username, CardStatus status, BigDecimal balance, LocalDate expiry) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setFullName(username);
        user.setPasswordHash("x");
        user.setRole(com.nikolaykukin.bankcards.entity.UserRole.USER);

        CardEntity c = new CardEntity();
        c.setUser(user);
        c.setLast4("0000");
        c.setCardNumberEncrypted("enc");
        c.setOwnerName(username);
        c.setExpiryDate(expiry);
        c.setStatus(status);
        c.setBalance(balance);
        c.setBlockRequested(false);
        return c;
    }
}

