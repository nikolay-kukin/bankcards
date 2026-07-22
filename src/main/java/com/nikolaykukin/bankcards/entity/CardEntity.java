package com.nikolaykukin.bankcards.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Сущность банковской карты.
 * Хранит зашифрованный номер, владельца, срок действия, статус, баланс и принадлежность пользователю.
 */
@Setter
@Getter
@Entity
@Table(name = "cards")
public class CardEntity {

    /**
     * Уникальный идентификатор карты.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Зашифрованный номер карты.
     */
    @Column(name = "card_number_encrypted", nullable = false)
    private String cardNumberEncrypted;

    /**
     * Последние 4 цифры номера карты.
     */
    @Column(name = "last4", nullable = false, length = 4)
    private String last4;

    /**
     * Имя владельца карты.
     */
    @Column(name = "owner_name", nullable = false, length = 255)
    private String ownerName;

    /**
     * Срок действия карты.
     */
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    /**
     * Статус карты (активна, заблокирована, истек срок).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CardStatus status;

    /**
     * Баланс карты.
     */
    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    /**
     * Признак, что пользователь запросил блокировку карты.
     */
    @Column(name = "block_requested", nullable = false)
    private boolean blockRequested;

    /**
     * Пользователь-владелец карты.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    // Для сущности логгер обычно не требуется, если не реализованы бизнес-методы.
}

