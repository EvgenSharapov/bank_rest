package com.example.bankcards.controller;

import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.dto.response.ApiResponse;
import com.example.bankcards.dto.response.TransactionResponse;
import com.example.bankcards.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Транзакции", description = "API для управления переводами между картами")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    @Operation(summary = "Перевод между своими картами")
    public ResponseEntity<ApiResponse<TransactionResponse>> transferBetweenCards(
        @Valid @RequestBody TransferRequest request) {

        TransactionResponse transactionResponse = transactionService.transferBetweenOwnCards(request);

        return ResponseEntity.ok(
            ApiResponse.success("Transfer completed successfully", transactionResponse)
        );
    }

    @GetMapping
    @Operation(summary = "Получить транзакции текущего пользователя")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getUserTransactions(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") Sort.Direction sortDirection) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<TransactionResponse> transactions = transactionService.getUserTransactions(pageable);

        return ResponseEntity.ok(
            ApiResponse.success("Transactions retrieved successfully", transactions)
        );
    }

    @GetMapping("/card/{cardId}")
    @Operation(summary = "Получить транзакции по конкретной карте")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getCardTransactions(
        @PathVariable Long cardId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") Sort.Direction sortDirection) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<TransactionResponse> transactions = transactionService.getCardTransactions(cardId, pageable);

        return ResponseEntity.ok(
            ApiResponse.success("Card transactions retrieved successfully", transactions)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить транзакцию по ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(
        @PathVariable Long id) {

        TransactionResponse transactionResponse = transactionService.getTransactionById(id);

        return ResponseEntity.ok(
            ApiResponse.success("Transaction retrieved successfully", transactionResponse)
        );
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Отменить транзакцию")
    public ResponseEntity<ApiResponse<TransactionResponse>> cancelTransaction(
        @PathVariable Long id) {

        TransactionResponse transactionResponse = transactionService.cancelTransaction(id);

        return ResponseEntity.ok(
            ApiResponse.success("Transaction cancelled successfully", transactionResponse)
        );
    }

    @GetMapping("/stats")
    @Operation(summary = "Получить статистику переводов за период")
    public ResponseEntity<ApiResponse<BigDecimal>> getTransactionStats(
        @RequestParam String startDate,
        @RequestParam String endDate) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime start = LocalDateTime.parse(startDate, formatter);
        LocalDateTime end = LocalDateTime.parse(endDate, formatter);

        BigDecimal totalTransferred = transactionService.getUserTransactionStats(start, end);

        return ResponseEntity.ok(
            ApiResponse.success("Transaction statistics retrieved successfully", totalTransferred)
        );
    }
}
