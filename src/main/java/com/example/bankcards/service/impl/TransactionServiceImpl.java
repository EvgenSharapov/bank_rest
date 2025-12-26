package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.dto.response.TransactionResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AuthorizationException;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.TransactionException;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.security.CurrentUserProvider;
import com.example.bankcards.security.util.SecurityUtils;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.encryption.CardEncryptor;
import com.example.bankcards.service.TransactionService;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.encryption.HashGenerator;
import com.example.bankcards.util.finder.CardFinder;
import com.example.bankcards.util.validation.CardValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final CardService cardService;
    private final CardEncryptor encryptionService;
    private final CardFinder cardFinder;
    private final CardValidator cardValidator;
    private final HashGenerator hashGenerator;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional
    public TransactionResponse transferBetweenOwnCards(TransferRequest request) {
        log.info("Processing transfer: {} from {} to {}",
            request.getAmount(), request.getFromCardNumber(), request.getToCardNumber());

        User currentUser = currentUserProvider.getCurrentUser();

        // Валидация суммы
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransactionException.InvalidTransactionAmountException();
        }

        // Находим карты
        Card fromCard = cardFinder.findByNumber(request.getFromCardNumber());
        Card toCard = cardFinder.findByNumber(request.getToCardNumber());

        // Проверяем принадлежность карт
        if (!fromCard.getOwner().getId().equals(currentUser.getId())) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        if (!toCard.getOwner().getId().equals(currentUser.getId())) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        // Проверяем, что это не перевод на ту же карту
        if (fromCard.getId().equals(toCard.getId())) {
            throw new BusinessException.SameAccountTransferException();
        }

        // Проверяем статус карт
        if (!fromCard.isActive()) {
            throw new BusinessException.CardBlockedException();
        }

        if (fromCard.isExpired()) {
            throw new BusinessException.CardExpiredException();
        }

        if (!toCard.isActive()) {
            throw new BusinessException.CardBlockedException();
        }

        if (toCard.isExpired()) {
            throw new BusinessException.CardExpiredException();
        }

        // Проверяем достаточность средств
        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ValidationException.InsufficientBalanceException();
        }

        // Проверяем лимиты
        BigDecimal dailyLimit = new BigDecimal("1000000");
        BigDecimal dailyTransferred = getUserTransactionStats(
            LocalDateTime.now().withHour(0).withMinute(0).withSecond(0),
            LocalDateTime.now()
        );

        if (dailyTransferred.add(request.getAmount()).compareTo(dailyLimit) > 0) {
            throw new BusinessException.DailyLimitExceededException();
        }

        // перевод
        return executeTransfer(fromCard, toCard, request.getAmount(), request.getDescription());
    }

    @Override
    public TransactionResponse getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException.TransactionNotFoundException(id));

        User currentUser = currentUserProvider.getCurrentUser();

        // Проверяем права доступа
        if (!isTransactionParticipant(transaction, currentUser) &&
            !SecurityUtils.hasRole("ROLE_ADMIN")) {
            throw new AuthorizationException.AccessDeniedException("transaction");
        }

        return convertToResponse(transaction);
    }

    @Override
    public Page<TransactionResponse> getUserTransactions(Pageable pageable) {
        User currentUser = currentUserProvider.getCurrentUser();

        Page<Transaction> transactions = transactionRepository.findUserTransactionsWithFilters(
            currentUser.getId(),
            null, // все статусы
            pageable
        );

        return transactions.map(this::convertToResponse);
    }

    @Override
    public Page<TransactionResponse> getCardTransactions(Long cardId, Pageable pageable) {
        User currentUser = currentUserProvider.getCurrentUser();

        // Проверяем, что карта принадлежит пользователю
        if (!cardService.isCardOwner(cardId, currentUser.getId())) {
            throw new AuthorizationException.AccessDeniedException("card transactions");
        }

        Page<Transaction> transactions = transactionRepository.findByFromCardId(cardId, pageable);
        transactions = transactions.map(transaction -> transaction);

        return transactions.map(this::convertToResponse);
    }

    @Override
    @Transactional
    public TransactionResponse cancelTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new NotFoundException.TransactionNotFoundException(transactionId));

        User currentUser = currentUserProvider.getCurrentUser();

        // Проверяем права доступа
        if (!isTransactionParticipant(transaction, currentUser) &&
            !SecurityUtils.hasRole("ROLE_ADMIN")) {
            throw new AuthorizationException.NotCardOwnerException();
        }

        // Проверяем возможность отмены
        if (transaction.getStatus() != Transaction.TransactionStatus.COMPLETED) {
            throw new TransactionException.TransactionCancellationException(
                "Only completed transactions can be cancelled"
            );
        }

        // Проверяем время (например, можно отменить только в течение 24 часов)
        if (transaction.getCreatedAt().isBefore(LocalDateTime.now().minusHours(24))) {
            throw new TransactionException.TransactionCancellationException(
                "Transaction is too old to cancel"
            );
        }

        // Отменяем транзакцию (возвращаем средства)
        return reverseTransaction(transaction);
    }

    @Override
    public BigDecimal getUserTransactionStats(LocalDateTime startDate, LocalDateTime endDate) {
        User currentUser = currentUserProvider.getCurrentUser();

        return transactionRepository.getTotalTransferredAmount(
            currentUser.getId(),
            startDate,
            endDate
        ).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO);
    }

    @Transactional
    protected TransactionResponse executeTransfer(Card fromCard, Card toCard,
        BigDecimal amount, String description) {
        try {
            // Создаем транзакцию
            Transaction transaction = Transaction.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(amount)
                .commission(BigDecimal.ZERO) // Без комиссии для своих карт
                .totalAmount(amount)
                .currency("RUB")
                .status(Transaction.TransactionStatus.PENDING)
                .description(description)
                .build();

            Transaction savedTransaction = transactionRepository.save(transaction);

            // Обновляем балансы
            cardService.updateCardBalance(fromCard, amount.negate());
            cardService.updateCardBalance(toCard, amount);

            // Обновляем статус транзакции
            savedTransaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            Transaction completedTransaction = transactionRepository.save(savedTransaction);

            log.info("Transfer completed successfully. Transaction ID: {}",
                completedTransaction.getTransactionId());

            return convertToResponse(completedTransaction);

        } catch (Exception e) {
            log.error("Transfer failed: {}", e.getMessage(), e);
            throw new TransactionException.TransactionProcessingException(e.getMessage());
        }
    }

    @Transactional
    protected TransactionResponse reverseTransaction(Transaction transaction) {
        try {
            // Возвращаем средства
            cardService.updateCardBalance(transaction.getToCard(),
                transaction.getAmount().negate());
            cardService.updateCardBalance(transaction.getFromCard(),
                transaction.getAmount());

            // Обновляем статус транзакции
            transaction.setStatus(Transaction.TransactionStatus.CANCELLED);
            Transaction cancelledTransaction = transactionRepository.save(transaction);

            log.info("Transaction {} cancelled successfully", transaction.getTransactionId());

            return convertToResponse(cancelledTransaction);

        } catch (Exception e) {
            log.error("Failed to cancel transaction: {}", e.getMessage(), e);
            throw new TransactionException.TransactionCancellationException("Failed to cancel transaction: " + e.getMessage());
        }
    }

    private boolean isTransactionParticipant(Transaction transaction, User user) {
        return transaction.getFromCard().getOwner().getId().equals(user.getId()) ||
               transaction.getToCard().getOwner().getId().equals(user.getId());
    }

    private TransactionResponse convertToResponse(Transaction transaction) {
        return TransactionResponse.builder()
            .id(transaction.getId())
            .transactionId(transaction.getTransactionId())
            .fromCardId(transaction.getFromCard().getId())
            .fromCardMasked(transaction.getFromCard().getCardNumberMasked())
            .toCardId(transaction.getToCard().getId())
            .toCardMasked(transaction.getToCard().getCardNumberMasked())
            .amount(transaction.getAmount())
            .commission(transaction.getCommission())
            .totalAmount(transaction.getTotalAmount())
            .currency(transaction.getCurrency())
            .status(transaction.getStatus())
            .description(transaction.getDescription())
            .createdAt(transaction.getCreatedAt())
            .build();
    }
}
