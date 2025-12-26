package com.example.bankcards.service;

import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.dto.response.TransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TransactionService {
    TransactionResponse transferBetweenOwnCards(TransferRequest request);
    TransactionResponse getTransactionById(Long id);
    Page<TransactionResponse> getUserTransactions(Pageable pageable);
    Page<TransactionResponse> getCardTransactions(Long cardId, Pageable pageable);
    TransactionResponse cancelTransaction(Long transactionId);
    BigDecimal getUserTransactionStats(LocalDateTime startDate, LocalDateTime endDate);
}
