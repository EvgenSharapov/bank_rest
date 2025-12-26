package com.example.bankcards.util.common;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class AmountFormatter {

    private AmountFormatter() {
    }

    private static final NumberFormat CURRENCY_FORMATTER =
        DecimalFormat.getCurrencyInstance(new Locale("ru", "RU"));

    private static final DecimalFormat DECIMAL_FORMATTER =
        new DecimalFormat("#,##0.00");

    public static String formatCurrency(BigDecimal amount) {
        return amount != null ? CURRENCY_FORMATTER.format(amount) : "0.00 ₽";
    }

    public static String formatDecimal(BigDecimal amount) {
        return amount != null ? DECIMAL_FORMATTER.format(amount) : "0.00";
    }

    public static BigDecimal parseAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            // Убираем все нецифровые символы, кроме точки и запятой
            String cleaned = amountStr.replaceAll("[^\\d.,]", "")
                .replace(',', '.');
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount format: " + amountStr);
        }
    }

    public static boolean isPositive(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isZeroOrPositive(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) >= 0;
    }
}
