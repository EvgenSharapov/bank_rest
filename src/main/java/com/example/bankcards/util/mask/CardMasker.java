package com.example.bankcards.util.mask;

import com.example.bankcards.util.encryption.CardEncryptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CardMasker {

    @Value("${bank.card.mask.pattern:**** **** **** %s}")
    private String maskPattern;

    @Value("${bank.card.mask.last-digits:4}")
    private int lastDigits;

    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < lastDigits) {
            return String.format(maskPattern, "****");
        }

        String lastDigitsStr = cardNumber.substring(cardNumber.length() - lastDigits);
        return String.format(maskPattern, lastDigitsStr);
    }

    public String maskCardNumber(String encryptedCardNumber, CardEncryptor encryptor) {
        try {
            String decrypted = encryptor.decrypt(encryptedCardNumber);
            return maskCardNumber(decrypted);
        } catch (Exception e) {
            return "**** **** **** ****";
        }
    }

    public String getLastDigits(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < lastDigits) {
            return "****";
        }
        return cardNumber.substring(cardNumber.length() - lastDigits);
    }
}
