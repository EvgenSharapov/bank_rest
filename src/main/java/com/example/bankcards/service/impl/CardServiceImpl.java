package com.example.bankcards.service.impl;

import com.example.bankcards.dto.CardFilterRequest;
import com.example.bankcards.dto.request.CardStatusRequest;
import com.example.bankcards.dto.request.CreateCardRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AuthorizationException;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.CardException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.CurrentUserProvider;
import com.example.bankcards.security.util.SecurityUtils;
import com.example.bankcards.util.encryption.HashGenerator;
import com.example.bankcards.util.finder.CardFinder;
import com.example.bankcards.util.generator.CardNumberGenerator;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.encryption.CardEncryptor;
import com.example.bankcards.util.generator.CvvGenerator;
import com.example.bankcards.util.mask.CardMasker;
import com.example.bankcards.util.validation.CardValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardNumberGenerator cardNumberGenerator;
    private final CvvGenerator cvvGenerator;
    private final CardEncryptor cardEncryptor;
    private final HashGenerator hashGenerator;
    private final CardMasker cardMasker;
    private final CardValidator cardValidator;
    private final CardFinder cardFinder;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional
    public CardResponse createCard(CreateCardRequest request) {
        log.info("Creating new card for user ID: {}", request.getOwnerId());

        if (!cardValidator.validateExpirationDate(request.getExpirationDate())) {
            throw new ValidationException.InvalidExpirationDateException();
        }

        User owner = userRepository.findById(request.getOwnerId())
            .orElseThrow(() -> new NotFoundException.UserNotFoundException(request.getOwnerId()));

        String cardNumber = cardNumberGenerator.generateCardNumber();
        String cvv = cvvGenerator.generateCVV();

        if (!cardValidator.validateCardNumber(cardNumber)) {
            throw new CardException.CardCreationException("Invalid card number generated");
        }

        if (!cardValidator.validateCvv(cvv)) {
            throw new CardException.CardCreationException("Invalid CVV generated");
        }

        String encryptedCardNumber = cardEncryptor.encrypt(cardNumber);
        String encryptedCvv = cardEncryptor.encrypt(cvv);
        String cardNumberHash = hashGenerator.generateHash(cardNumber);
        String cardNumberMasked = cardMasker.maskCardNumber(cardNumber);

        if (cardRepository.existsByCardNumberHash(cardNumberHash)) {
            throw new ValidationException.DuplicateDataException(
                "card number",
                cardMasker.maskCardNumber(cardNumber)
            );
        }

        Card card = Card.builder()
            .cardNumber(encryptedCardNumber)
            .cardNumberHash(cardNumberHash)
            .cardNumberMasked(cardNumberMasked)
            .cardHolder(request.getCardHolder())
            .expirationDate(request.getExpirationDate())
            .cvv(encryptedCvv)
            .status(Card.CardStatus.ACTIVE)
            .balance(BigDecimal.ZERO)
            .owner(owner)
            .build();

        Card savedCard = cardRepository.save(card);
        log.info("Card created successfully with ID: {}, masked number: {}",
            savedCard.getId(), savedCard.getCardNumberMasked());

        return convertToResponse(savedCard);
    }

    @Override
    public CardResponse getCardById(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();
        Card card = cardRepository.findById(id)
            .orElseThrow(() -> new NotFoundException.CardNotFoundException(id));

        // Проверяем права доступа
        if (!isCardOwner(id, currentUser.getId()) &&
            !SecurityUtils.hasRole("ROLE_ADMIN")) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        return convertToResponse(card);
    }

    @Override
    public CardResponse getCardByNumber(String cardNumber) {
        User currentUser = currentUserProvider.getCurrentUser();
        Card card = cardFinder.findByNumber(cardNumber);

        if (!isCardOwner(card.getId(), currentUser.getId()) &&
            !SecurityUtils.hasRole("ROLE_ADMIN")) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        return convertToResponse(card);
    }

    @Override
    public Page<CardResponse> getUserCards(CardFilterRequest filterRequest) {
        User currentUser = currentUserProvider.getCurrentUser();

        Page<Card> cards = cardRepository.findCardsByOwnerWithFilters(
            currentUser.getId(),
            filterRequest.getStatus(),
            filterRequest.toPageable()
        );

        return cards.map(this::convertToResponse);
    }

    @Override
    public Page<CardResponse> getAllCards(CardFilterRequest filterRequest) {
        User currentUser = currentUserProvider.getCurrentUser();

        SecurityUtils.checkRole("ROLE_ADMIN");

        Page<Card> cards;
        if (filterRequest.getStatus() != null) {
            cards = cardRepository.findByStatus(filterRequest.getStatus(), filterRequest.toPageable());
        } else {
            cards = cardRepository.findAll(filterRequest.toPageable());
        }

        return cards.map(this::convertToResponse);
    }

    @Override
    @Transactional
    public CardResponse updateCardStatus(Long cardId, CardStatusRequest request) {
        User currentUser = currentUserProvider.getCurrentUser();
        Card card = getCardEntityById(cardId);

        // Проверяем права доступа
        if (!isCardOwner(cardId, currentUser.getId()) &&
            !SecurityUtils.hasRole("ROLE_ADMIN")) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        // Проверяем возможность изменения статуса
        validateStatusChange(card.getStatus(), request.getStatus());

        card.setStatus(request.getStatus());
        Card updatedCard = cardRepository.save(card);

        log.info("Card {} status updated to {} by user {}",
            cardId, request.getStatus(), currentUser.getUsername());

        return convertToResponse(updatedCard);
    }

    @Override
    @Transactional
    public CardResponse activateCard(Long cardId) {
        Card card = getCardEntityById(cardId);

        // Проверяем, не истек ли срок действия
        if (card.isExpired()) {
            throw new BusinessException.CardExpiredException();
        }

        card.setStatus(Card.CardStatus.ACTIVE);
        Card updatedCard = cardRepository.save(card);

        return convertToResponse(updatedCard);
    }

    @Override
    @Transactional
    public CardResponse blockCard(Long cardId, String reason) {
        Card card = getCardEntityById(cardId);

        if (card.getStatus() == Card.CardStatus.BLOCKED) {
            throw new CardException.CardStatusChangeException(
                card.getStatus().name(),
                Card.CardStatus.BLOCKED.name()
            );
        }

        card.setStatus(Card.CardStatus.BLOCKED);
        Card updatedCard = cardRepository.save(card);

        log.info("Card {} blocked. Reason: {}", cardId, reason);

        return convertToResponse(updatedCard);
    }

    @Override
    @Transactional
    public CardResponse unblockCard(Long cardId) {
        Card card = getCardEntityById(cardId);

        if (card.isExpired()) {
            throw new BusinessException.CardExpiredException();
        }

        card.setStatus(Card.CardStatus.ACTIVE);
        Card updatedCard = cardRepository.save(card);

        return convertToResponse(updatedCard);
    }

    @Override
    @Transactional
    public void deleteCard(Long cardId) {
        User currentUser = currentUserProvider.getCurrentUser();
        Card card = getCardEntityById(cardId);

        // Проверяем права доступа
        if (!isCardOwner(cardId, currentUser.getId()) &&
            !SecurityUtils.hasRole("ROLE_ADMIN")) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        // Проверяем баланс
        if (card.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new CardException.CardDeletionException("Card has positive balance");
        }

        cardRepository.delete(card);
        log.info("Card {} deleted by user {}", cardId, currentUser.getUsername());
    }

    @Override
    public BigDecimal getCardBalance(Long cardId) {
        Card card = getCardEntityById(cardId);
        User currentUser = currentUserProvider.getCurrentUser();

        // Проверяем права доступа
        if (!isCardOwner(cardId, currentUser.getId())) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        return card.getBalance();
    }

    @Override
    public BigDecimal getTotalUserBalance() {
        User currentUser = currentUserProvider.getCurrentUser();
        return cardRepository.getTotalBalanceByUserId(currentUser.getId())
            .orElse(BigDecimal.ZERO);
    }

    @Override
    public Card getCardEntityById(Long cardId) {
        return cardFinder.findById(cardId);
    }

    @Override
    public Card getCardEntityByNumber(String cardNumber) {
        return cardFinder.findByNumber(cardNumber);
    }

    @Override
    public boolean isCardOwner(Long cardId, Long userId) {
        return cardRepository.findByIdAndOwnerId(cardId, userId).isPresent();
    }

    @Override
    public List<Card> getUserActiveCards() {
        User currentUser = currentUserProvider.getCurrentUser();
        return cardRepository.findByOwnerIdAndStatus(
            currentUser.getId(),
            Card.CardStatus.ACTIVE
        );
    }

    @Override
    @Transactional
    public void updateCardBalance(Card card, BigDecimal amount) {
        if (card.getStatus() != Card.CardStatus.ACTIVE) {
            throw new BusinessException.CardBlockedException();
        }

        if (card.isExpired()) {
            throw new BusinessException.CardExpiredException();
        }

        BigDecimal newBalance = card.getBalance().add(amount);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException.InsufficientBalanceException();
        }

        card.setBalance(newBalance);
        cardRepository.save(card);
        log.debug("Card {} balance updated: {}", card.getId(), newBalance);
    }

    @Override
    public CardResponse convertToResponse(Card card) {
        return CardResponse.builder()
            .id(card.getId())
            .cardNumberMasked(card.getCardNumberMasked())
            .cardHolder(card.getCardHolder())
            .expirationDate(card.getExpirationDate())
            .status(card.getStatus())
            .balance(card.getBalance())
            .ownerId(card.getOwner().getId())
            .ownerName(card.getOwner().getFullName())
            .createdAt(card.getCreatedAt())
            .updatedAt(card.getUpdatedAt())
            .expired(card.isExpired())
            .active(card.isActive())
            .build();
    }

    private void validateStatusChange(Card.CardStatus currentStatus, Card.CardStatus newStatus) {
        if (currentStatus == Card.CardStatus.EXPIRED && newStatus != Card.CardStatus.EXPIRED) {
            throw new CardException.CardStatusChangeException(
                currentStatus.name(),
                newStatus.name()
            );
        }

        if (currentStatus == Card.CardStatus.EXPIRED && newStatus == Card.CardStatus.ACTIVE) {
            throw new BusinessException.CardExpiredException();
        }
    }

    // Метод для обновления статуса просроченных карт (можно вызывать по расписанию)
    @Transactional
    public void updateExpiredCardsStatus() {
        List<Card> activeCards = cardRepository.findByStatus(Card.CardStatus.ACTIVE,
            org.springframework.data.domain.Pageable.unpaged()).getContent();

        List<Card> expiredCards = activeCards.stream()
            .filter(Card::isExpired)
            .peek(card -> card.setStatus(Card.CardStatus.EXPIRED))
            .collect(Collectors.toList());

        if (!expiredCards.isEmpty()) {
            cardRepository.saveAll(expiredCards);
            log.info("Updated status for {} expired cards", expiredCards.size());
        }
    }
}
