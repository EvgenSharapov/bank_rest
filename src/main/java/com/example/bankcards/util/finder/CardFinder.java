package com.example.bankcards.util.finder;

import com.example.bankcards.entity.Card;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.encryption.HashGenerator;
import com.example.bankcards.util.mask.CardMasker;
import com.example.bankcards.util.validation.CardValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardFinder {

    private final CardRepository cardRepository;
    private final CardValidator cardValidator;
    private final HashGenerator hashGenerator;
    private final CardMasker cardMasker;

    public Card findByNumber(String cardNumber) {
        log.debug("Finding card by number: {}", cardMasker.maskCardNumber(cardNumber));

        if (!cardValidator.validateCardNumber(cardNumber)) {
            throw new ValidationException.InvalidCardNumberException(cardNumber);
        }

        String cardNumberHash = hashGenerator.generateHash(cardNumber);

        return cardRepository.findByCardNumberHash(cardNumberHash)
            .orElseThrow(() -> {
                String maskedNumber = cardMasker.maskCardNumber(cardNumber);
                log.warn("Card not found: {}", maskedNumber);
                return new NotFoundException.CardNotFoundException(maskedNumber);
            });
    }

    public Card findById(Long cardId) {
        log.debug("Finding card by ID: {}", cardId);

        return cardRepository.findById(cardId)
            .orElseThrow(() -> {
                log.warn("Card not found with ID: {}", cardId);
                return new NotFoundException.CardNotFoundException(cardId);
            });
    }
}
