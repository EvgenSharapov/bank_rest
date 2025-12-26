package com.example.bankcards.controller;

import com.example.bankcards.dto.CardFilterRequest;
import com.example.bankcards.dto.request.CardStatusRequest;
import com.example.bankcards.dto.request.CreateCardRequest;
import com.example.bankcards.dto.response.ApiResponse;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Карты", description = "API для управления банковскими картами")
@SecurityRequirement(name = "bearerAuth")
public class CardController {

    private final CardService cardService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать новую карту (только для ADMIN)")
    public ResponseEntity<ApiResponse<CardResponse>> createCard(
        @Valid @RequestBody CreateCardRequest request) {

        CardResponse cardResponse = cardService.createCard(request);

        return ResponseEntity.ok(
            ApiResponse.success("Card created successfully", cardResponse)
        );
    }

    @GetMapping
    @Operation(summary = "Получить карты текущего пользователя")
    public ResponseEntity<ApiResponse<Page<CardResponse>>> getUserCards(
        @RequestParam(required = false) Card.CardStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortDirection) {

        CardFilterRequest filterRequest = new CardFilterRequest();
        filterRequest.setStatus(status);
        filterRequest.setPage(page);
        filterRequest.setSize(size);
        filterRequest.setSortBy(sortBy);
        filterRequest.setSortDirection(org.springframework.data.domain.Sort.Direction.fromString(sortDirection));

        Page<CardResponse> cards = cardService.getUserCards(filterRequest);

        return ResponseEntity.ok(
            ApiResponse.success("Cards retrieved successfully", cards)
        );
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить все карты (только для ADMIN)")
    public ResponseEntity<ApiResponse<Page<CardResponse>>> getAllCards(
        @RequestParam(required = false) Card.CardStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortDirection) {

        CardFilterRequest filterRequest = new CardFilterRequest();
        filterRequest.setStatus(status);
        filterRequest.setPage(page);
        filterRequest.setSize(size);
        filterRequest.setSortBy(sortBy);
        filterRequest.setSortDirection(org.springframework.data.domain.Sort.Direction.fromString(sortDirection));

        Page<CardResponse> cards = cardService.getAllCards(filterRequest);

        return ResponseEntity.ok(
            ApiResponse.success("All cards retrieved successfully", cards)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить карту по ID")
    public ResponseEntity<ApiResponse<CardResponse>> getCardById(
        @PathVariable Long id) {

        CardResponse cardResponse = cardService.getCardById(id);

        return ResponseEntity.ok(
            ApiResponse.success("Card retrieved successfully", cardResponse)
        );
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Получить баланс карты")
    public ResponseEntity<ApiResponse<BigDecimal>> getCardBalance(
        @PathVariable Long id) {

        BigDecimal balance = cardService.getCardBalance(id);

        return ResponseEntity.ok(
            ApiResponse.success("Balance retrieved successfully", balance)
        );
    }

    @GetMapping("/balance/total")
    @Operation(summary = "Получить общий баланс всех карт пользователя")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalBalance() {
        BigDecimal totalBalance = cardService.getTotalUserBalance();

        return ResponseEntity.ok(
            ApiResponse.success("Total balance retrieved successfully", totalBalance)
        );
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Изменить статус карты")
    public ResponseEntity<ApiResponse<CardResponse>> updateCardStatus(
        @PathVariable Long id,
        @Valid @RequestBody CardStatusRequest request) {

        CardResponse cardResponse = cardService.updateCardStatus(id, request);

        return ResponseEntity.ok(
            ApiResponse.success("Card status updated successfully", cardResponse)
        );
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Активировать карту (только для ADMIN)")
    public ResponseEntity<ApiResponse<CardResponse>> activateCard(
        @PathVariable Long id) {

        CardResponse cardResponse = cardService.activateCard(id);

        return ResponseEntity.ok(
            ApiResponse.success("Card activated successfully", cardResponse)
        );
    }

    @PostMapping("/{id}/block")
    @Operation(summary = "Заблокировать карту")
    public ResponseEntity<ApiResponse<CardResponse>> blockCard(
        @PathVariable Long id,
        @RequestParam(required = false) String reason) {

        CardResponse cardResponse = cardService.blockCard(id, reason);

        return ResponseEntity.ok(
            ApiResponse.success("Card blocked successfully", cardResponse)
        );
    }

    @PostMapping("/{id}/unblock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Разблокировать карту (только для ADMIN)")
    public ResponseEntity<ApiResponse<CardResponse>> unblockCard(
        @PathVariable Long id) {

        CardResponse cardResponse = cardService.unblockCard(id);

        return ResponseEntity.ok(
            ApiResponse.success("Card unblocked successfully", cardResponse)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить карту")
    public ResponseEntity<ApiResponse<Void>> deleteCard(
        @PathVariable Long id) {

        cardService.deleteCard(id);

        return ResponseEntity.ok(
            ApiResponse.success("Card deleted successfully", null)
        );
    }

    @GetMapping("/active")
    @Operation(summary = "Получить активные карты пользователя")
    public ResponseEntity<ApiResponse<Iterable<CardResponse>>> getActiveCards() {
        var activeCards = cardService.getUserActiveCards().stream()
            .map(cardService::convertToResponse)
            .toList();

        return ResponseEntity.ok(
            ApiResponse.success("Active cards retrieved successfully", activeCards)
        );
    }
}
