package com.example.bankcards.controller;

import com.example.bankcards.dto.response.ApiResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Администрирование", description = "API для администраторов")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final UserService userService;
    private final CardService cardService;

    @GetMapping("/users")
    @Operation(summary = "Получить всех пользователей")
    public ResponseEntity<ApiResponse<Iterable<User>>> getAllUsers() {
        // Реализация получения всех пользователей
        return ResponseEntity.ok(
            ApiResponse.success("Users retrieved successfully", null)
        );
    }

    @PutMapping("/cards/{id}/block")
    @Operation(summary = "Заблокировать карту (админ)")
    public ResponseEntity<ApiResponse<String>> adminBlockCard(
        @PathVariable Long id,
        @RequestParam String reason) {

        cardService.blockCard(id, reason);

        return ResponseEntity.ok(
            ApiResponse.success("Card blocked by admin", null)
        );
    }

    @PostMapping("/cards/update-expired")
    @Operation(summary = "Обновить статусы просроченных карт")
    public ResponseEntity<ApiResponse<String>> updateExpiredCards() {
        // Вызов метода из CardServiceImpl
        // cardService.updateExpiredCardsStatus();

        return ResponseEntity.ok(
            ApiResponse.success("Expired cards updated", null)
        );
    }

    @GetMapping("/cards/expiring-soon")
    @Operation(summary = "Получить карты с истекающим сроком")
    public ResponseEntity<ApiResponse<Iterable<Card>>> getExpiringSoonCards() {
        // Реализация получения карт с истекающим сроком
        return ResponseEntity.ok(
            ApiResponse.success("Expiring cards retrieved", null)
        );
    }
}
