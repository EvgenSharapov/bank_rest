package com.example.bankcards.util.generator;

import com.example.bankcards.util.validation.CardValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Slf4j
@Component
@RequiredArgsConstructor
public class CvvGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${bank.card.validation.cvv-length:3}")
    private int cvvLength;

    public String generateCVV() {
        StringBuilder cvv = new StringBuilder();
        for (int i = 0; i < cvvLength; i++) {
            cvv.append(RANDOM.nextInt(10));
        }

        String result = cvv.toString();
        log.debug("Generated CVV: ***");

        return result;
    }
}
