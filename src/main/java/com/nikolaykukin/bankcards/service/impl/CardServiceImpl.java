package com.nikolaykukin.bankcards.service.impl;

import com.nikolaykukin.bankcards.dto.CardCreateRequestDto;
import com.nikolaykukin.bankcards.dto.CardResponseDto;
import com.nikolaykukin.bankcards.dto.CardSearchRequestDto;
import com.nikolaykukin.bankcards.dto.CardStatusUpdateRequestDto;
import com.nikolaykukin.bankcards.dto.PageResponseDto;
import com.nikolaykukin.bankcards.dto.TransferRequestDto;
import com.nikolaykukin.bankcards.entity.CardEntity;
import com.nikolaykukin.bankcards.entity.CardStatus;
import com.nikolaykukin.bankcards.entity.UserEntity;
import com.nikolaykukin.bankcards.exception.ForbiddenOperationException;
import com.nikolaykukin.bankcards.exception.NotFoundException;
import com.nikolaykukin.bankcards.repository.CardRepository;
import com.nikolaykukin.bankcards.repository.UserRepository;
import com.nikolaykukin.bankcards.service.usecase.CardService;
import com.nikolaykukin.bankcards.util.CardNumberUtil;
import com.nikolaykukin.bankcards.util.CryptoUtil;
import com.nikolaykukin.bankcards.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Реализация бизнес-логики для управления банковскими картами.
 */
@Service
public class CardServiceImpl implements CardService {

    private static final Logger log = LoggerFactory.getLogger(CardServiceImpl.class);

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CryptoUtil cryptoUtil;

    public CardServiceImpl(CardRepository cardRepository, UserRepository userRepository, CryptoUtil cryptoUtil) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.cryptoUtil = cryptoUtil;
    }

    /**
     * Создать новую карту.
     */
    @Override
    @Transactional
    public CardResponseDto createCard(CardCreateRequestDto request) {
        log.info("Создание карты для пользователя: {}", request.getUserId());
        CardNumberUtil.validateBasic(request.getCardNumber());
        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        String normalized = CardNumberUtil.normalize(request.getCardNumber());
        String encrypted = cryptoUtil.encryptToBase64(normalized);

        CardEntity card = new CardEntity();
        card.setUser(user);
        card.setCardNumberEncrypted(encrypted);
        card.setLast4(CardNumberUtil.last4(normalized));
        card.setOwnerName(request.getOwnerName());
        card.setExpiryDate(request.getExpiryDate());
        card.setBalance(request.getInitialBalance());
        card.setBlockRequested(false);

        if (request.getExpiryDate().isBefore(LocalDate.now())) {
            card.setStatus(CardStatus.EXPIRED);
        } else {
            card.setStatus(CardStatus.ACTIVE);
        }

        CardEntity saved = cardRepository.save(card);
        log.info("Карта создана с id: {}", saved.getId());
        return toDto(saved);
    }

    /**
     * Получить карту по ID (для администратора).
     */
    @Override
    @Transactional(readOnly = true)
    public CardResponseDto getCardByIdForAdmin(Long cardId) {
        log.info("Администратор запрашивает карту по id: {}", cardId);
        CardEntity card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        refreshExpiredStatusIfNeeded(card);
        return toDto(card);
    }

    /**
     * Получить карту по ID (для текущего пользователя).
     */
    @Override
    @Transactional(readOnly = true)
    public CardResponseDto getCardByIdForCurrentUser(Long cardId) {
        log.info("Пользователь запрашивает свою карту по id: {}", cardId);
        CardEntity card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        String username = SecurityUtil.currentUsername();
        if (!card.getUser().getUsername().equals(username)) {
            throw new ForbiddenOperationException("Card does not belong to current user");
        }
        refreshExpiredStatusIfNeeded(card);
        return toDto(card);
    }

    /**
     * Поиск карт для администратора.
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<CardResponseDto> searchCardsForAdmin(CardSearchRequestDto search, int page, int size) {
        log.info("Администратор ищет карты, страница: {}, размер: {}", page, size);
        Page<CardEntity> p = cardRepository.findAll(buildSpec(search, null),
                PageRequest.of(page, size, Sort.by("id").descending()));
        return toPageDto(p);
    }

    /**
     * Поиск карт для текущего пользователя.
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<CardResponseDto> searchCardsForCurrentUser(CardSearchRequestDto search, int page, int size) {
        log.info("Пользователь ищет свои карты, страница: {}, размер: {}", page, size);
        String username = SecurityUtil.currentUsername();
        Page<CardEntity> p = cardRepository.findAll(buildSpec(search, username),
                PageRequest.of(page, size, Sort.by("id").descending()));
        return toPageDto(p);
    }

    /**
     * Изменить статус карты.
     */
    @Override
    @Transactional
    public CardResponseDto updateStatus(Long cardId, CardStatusUpdateRequestDto request) {
        log.info("Изменение статуса карты {} на {}", cardId, request.getStatus());
        CardEntity card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        card.setStatus(CardStatus.valueOf(request.getStatus().name()));
        if (card.getStatus() != CardStatus.BLOCKED) {
            card.setBlockRequested(false);
        }
        return toDto(card);
    }

    /**
     * Удалить карту по ID.
     */
    @Override
    @Transactional
    public void deleteCard(Long cardId) {
        log.info("Удаление карты с id: {}", cardId);
        if (!cardRepository.existsById(cardId)) {
            throw new NotFoundException("Card not found");
        }
        cardRepository.deleteById(cardId);
    }

    /**
     * Перевод между собственными картами пользователя.
     */
    @Override
    @Transactional
    public void transferBetweenOwnCards(TransferRequestDto request) {
        log.info("Перевод между своими картами: {} -> {}, сумма: {}", request.getFromCardId(), request.getToCardId(), request.getAmount());
        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new IllegalStateException("Cannot transfer to the same card");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Amount must be positive");
        }

        String username = SecurityUtil.currentUsername();

        CardEntity from = cardRepository.findByIdForUpdate(request.getFromCardId())
                .orElseThrow(() -> new NotFoundException("From card not found"));
        CardEntity to = cardRepository.findByIdForUpdate(request.getToCardId())
                .orElseThrow(() -> new NotFoundException("To card not found"));

        if (!from.getUser().getUsername().equals(username) || !to.getUser().getUsername().equals(username)) {
            throw new ForbiddenOperationException("Both cards must belong to current user");
        }

        refreshExpiredStatusIfNeeded(from);
        refreshExpiredStatusIfNeeded(to);

        if (from.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("From card is not active");
        }
        if (to.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("To card is not active");
        }
        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(request.getAmount()));
        to.setBalance(to.getBalance().add(request.getAmount()));
        log.info("Перевод завершён: {} -> {}", request.getFromCardId(), request.getToCardId());
    }

    /**
     * Запросить блокировку своей карты.
     */
    @Override
    @Transactional
    public void requestBlockForCurrentUser(Long cardId) {
        log.info("Пользователь запрашивает блокировку карты {}", cardId);
        CardEntity card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        String username = SecurityUtil.currentUsername();
        if (!card.getUser().getUsername().equals(username)) {
            throw new ForbiddenOperationException("Card does not belong to current user");
        }
        card.setBlockRequested(true);
        log.info("Блокировка карты {} запрошена", cardId);
    }

    private void refreshExpiredStatusIfNeeded(CardEntity card) {
        if (card.getExpiryDate() != null && card.getExpiryDate().isBefore(LocalDate.now())) {
            if (card.getStatus() != CardStatus.EXPIRED) {
                card.setStatus(CardStatus.EXPIRED);
            }
        }
    }

    private PageResponseDto<CardResponseDto> toPageDto(Page<CardEntity> p) {
        PageResponseDto<CardResponseDto> dto = new PageResponseDto<>();
        dto.setContent(p.getContent().stream().map(this::toDto).toList());
        dto.setPage(p.getNumber());
        dto.setSize(p.getSize());
        dto.setTotalElements(p.getTotalElements());
        dto.setTotalPages(p.getTotalPages());
        return dto;
    }

    private CardResponseDto toDto(CardEntity card) {
        CardResponseDto dto = new CardResponseDto();
        dto.setId(card.getId());
        dto.setMaskedNumber(CardNumberUtil.maskByLast4(card.getLast4()));
        dto.setOwnerName(card.getOwnerName());
        dto.setExpiryDate(card.getExpiryDate() == null ? null : card.getExpiryDate().toString());
        dto.setStatus(com.nikolaykukin.bankcards.dto.CardStatus.valueOf(card.getStatus().name()));
        dto.setBalance(card.getBalance());
        dto.setBlockRequested(card.isBlockRequested());
        return dto;
    }

    private Specification<CardEntity> buildSpec(CardSearchRequestDto search, String usernameOrNull) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (usernameOrNull != null) {
                predicates.add(cb.equal(root.get("user").get("username"), usernameOrNull));
            }
            if (search != null) {
                if (search.getLast4() != null && !search.getLast4().isBlank()) {
                    predicates.add(cb.equal(root.get("last4"), search.getLast4()));
                }
                if (search.getStatus() != null) {
                    predicates.add(cb.equal(root.get("status"), CardStatus.valueOf(search.getStatus().name())));
                }
                if (search.getOwnerName() != null && !search.getOwnerName().isBlank()) {
                    predicates.add(cb.like(cb.lower(root.get("ownerName")),
                            "%" + search.getOwnerName().toLowerCase() + "%"));
                }
                if (search.getBlockRequested() != null) {
                    predicates.add(cb.equal(root.get("blockRequested"), search.getBlockRequested()));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

