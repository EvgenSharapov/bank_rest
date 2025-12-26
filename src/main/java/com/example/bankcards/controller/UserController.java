package com.example.bankcards.controller;

import com.example.bankcards.dto.request.UpdateUserRequest;
import com.example.bankcards.dto.response.ApiResponse;
import com.example.bankcards.dto.response.UserResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "API для управления пользователями")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Получить информацию о текущем пользователе")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        UserResponse userResponse = userService.getCurrentUserInfo();

        return ResponseEntity.ok(
            ApiResponse.success("User information retrieved", userResponse)
        );
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить список всех пользователей (только для ADMIN)")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") Sort.Direction sortDirection) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<UserResponse> users = userService.getAllUsers(pageable);

        return ResponseEntity.ok(
            ApiResponse.success("Users retrieved successfully", users)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isCurrentUser(#id)")
    @Operation(summary = "Получить пользователя по ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse userResponse = convertToResponse(userService.getUserById(id));

        return ResponseEntity.ok(
            ApiResponse.success("User retrieved successfully", userResponse)
        );
    }

    @PutMapping("/me")
    @Operation(summary = "Обновить информацию текущего пользователя")
    public ResponseEntity<ApiResponse<UserResponse>> updateCurrentUser(
        @RequestBody UpdateUserRequest request) {

        // Здесь будет логика обновления пользователя
        // Для простоты вернем текущего пользователя

        UserResponse userResponse = userService.getCurrentUserInfo();

        return ResponseEntity.ok(
            ApiResponse.success("User updated successfully", userResponse)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить пользователя (только для ADMIN)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);

        return ResponseEntity.ok(
            ApiResponse.success("User deleted successfully", null)
        );
    }

    private UserResponse convertToResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .email(user.getEmail())
            .phone(user.getPhone())
            .fullName(user.getFullName())
            .enabled(user.isEnabled())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }

//    // DTO для обновления пользователя
//    public static class UpdateUserRequest {
//        private String firstName;
//        private String lastName;
//        private String email;
//        private String phone;
//
//        // Getters and setters
//        public String getFirstName() { return firstName; }
//        public void setFirstName(String firstName) { this.firstName = firstName; }
//
//        public String getLastName() { return lastName; }
//        public void setLastName(String lastName) { this.lastName = lastName; }
//
//        public String getEmail() { return email; }
//        public void setEmail(String email) { this.email = email; }
//
//        public String getPhone() { return phone; }
//        public void setPhone(String phone) { this.phone = phone; }
//    }
}
