package com.nikolaykukin.bankcards.util;

/**
 * Утилитарные методы для работы с номерами банковских карт.
 */
public final class CardNumberUtil {

    private CardNumberUtil() {
    }

    /**
     * Удаляет все пробелы из строки.
     */
    public static String normalize(String input) {
        if (input == null) {
            return null;
        }
        return input.replaceAll("\\s+", "");
    }

    /**
     * Проверяет базовую валидность номера карты (16-19 цифр).
     */
    public static void validateBasic(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            throw new IllegalArgumentException("cardNumber is required");
        }
        String n = normalize(cardNumber);
        if (!n.matches("\\d{16,19}")) {
            throw new IllegalArgumentException("cardNumber must contain 16-19 digits");
        }
    }

    /**
     * Возвращает последние 4 цифры номера карты.
     */
    public static String last4(String cardNumber) {
        String n = normalize(cardNumber);
        return n.substring(n.length() - 4);
    }

    /**
     * Маскирует номер карты, оставляя только последние 4 цифры.
     */
    public static String maskByLast4(String last4) {
        return "**** **** **** " + last4;
    }
}

