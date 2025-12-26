package com.example.bankcards.util.validation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CardValidator {

    @Value("${bank.card.validation.card-number-length:16}")
    private int cardNumberLength;

    @Value("${bank.card.validation.cvv-length:3}")
    private int cvvLength;

    public boolean validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != cardNumberLength) {
            return false;
        }

        // Проверка, что все символы - цифры
        if (!cardNumber.matches("\\d+")) {
            return false;
        }

        // Алгоритм Луна для проверки контрольной суммы
        return isValidLuhn(cardNumber);
    }

    public boolean validateCvv(String cvv) {
        return cvv != null && cvv.length() == cvvLength && cvv.matches("\\d+");
    }

    public boolean validateExpirationDate(java.time.LocalDate expirationDate) {
        return expirationDate != null &&
               expirationDate.isAfter(java.time.LocalDate.now());
    }

    private boolean isValidLuhn(String number) {
        int sum = 0;
        boolean alternate = false;

        for (int i = number.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(number.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }

        return (sum % 10 == 0);
    }
}
