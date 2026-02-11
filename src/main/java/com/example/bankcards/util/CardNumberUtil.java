package com.example.bankcards.util;

public final class CardNumberUtil {

    private CardNumberUtil() {
    }

    public static String normalize(String input) {
        if (input == null) {
            return null;
        }
        return input.replaceAll("\\s+", "");
    }

    public static void validateBasic(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            throw new IllegalArgumentException("cardNumber is required");
        }
        String n = normalize(cardNumber);
        if (!n.matches("\\d{16,19}")) {
            throw new IllegalArgumentException("cardNumber must contain 16-19 digits");
        }
    }

    public static String last4(String cardNumber) {
        String n = normalize(cardNumber);
        return n.substring(n.length() - 4);
    }

    public static String maskByLast4(String last4) {
        return "**** **** **** " + last4;
    }
}

