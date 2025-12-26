package com.example.bankcards.util.generator;

import java.security.SecureRandom;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CardNumberGenerator {

    private static final SecureRandom random = new SecureRandom();

    @Value("${bank.card.validation.card-number-length:16}")
    private int cardNumberLength;

    @Value("${bank.card.bin:4276}")
    private String bin; // Bank Identification Number

    public String generateCardNumber() {
        StringBuilder cardNumber = new StringBuilder(bin);

        int digitsToGenerate = cardNumberLength - bin.length() - 1;
        for (int i = 0; i < digitsToGenerate; i++) {
            cardNumber.append(random.nextInt(10));
        }

        String numberWithoutCheckDigit = cardNumber.toString();
        int checkDigit = calculateLuhnCheckDigit(numberWithoutCheckDigit);
        cardNumber.append(checkDigit);

        String result = cardNumber.toString();
        log.debug("Generated card number (last 4): **** **** **** {}",
            result.substring(result.length() - 4));

        return result;
    }

    private int calculateLuhnCheckDigit(String number) {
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

        return (sum * 9) % 10;
    }
}
