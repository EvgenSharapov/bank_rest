package com.example.bankcards.util.validation;

import com.example.bankcards.dto.request.UpdateUserRequest;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserValidator {

    private final BankDataValidator bankDataValidator;

    /**
     * Валидация пользователя при создании
     */
    public void validateForCreation(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        validateUsername(user.getUsername());
        validateEmail(user.getEmail());
        validatePhone(user.getPhone());
        validateName(user.getFirstName(), "First name");
        validateName(user.getLastName(), "Last name");
    }

    /**
     * Валидация запроса на обновление пользователя
     */
    public void validateUpdateRequest(UpdateUserRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Update request cannot be null");
        }

        if (request.getId() == null) {
            throw new ValidationException("User ID is required");
        }

        // Валидация полей, если они предоставлены
        if (StringUtils.hasText(request.getFirstName())) {
            validateName(request.getFirstName(), "First name");
        }

        if (StringUtils.hasText(request.getLastName())) {
            validateName(request.getLastName(), "Last name");
        }

        if (StringUtils.hasText(request.getEmail())) {
            validateEmail(request.getEmail());
        }

        if (StringUtils.hasText(request.getPhone())) {
            validatePhone(request.getPhone());
        }
    }

    /**
     * Валидация email
     */
    public void validateEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw new ValidationException("Email is required");
        }

        if (!bankDataValidator.validateEmail(email)) {
            throw new ValidationException("Invalid email format");
        }

        if (email.length() > 255) {
            throw new ValidationException("Email is too long (max 255 characters)");
        }
    }

    /**
     * Валидация телефона
     */
    public void validatePhone(String phone) {
        if (StringUtils.hasText(phone) && !bankDataValidator.validatePhone(phone)) {
            throw new ValidationException("Invalid phone format");
        }
    }

    /**
     * Валидация имени/фамилии
     */
    public void validateName(String name, String fieldName) {
        if (!StringUtils.hasText(name)) {
            throw new ValidationException(fieldName + " is required");
        }

        if (name.length() < 2) {
            throw new ValidationException(fieldName + " must be at least 2 characters long");
        }

        if (name.length() > 50) {
            throw new ValidationException(fieldName + " is too long (max 50 characters)");
        }

        // Проверка на допустимые символы
        if (!name.matches("^[a-zA-Zа-яА-ЯёЁ\\s\\-']+$")) {
            throw new ValidationException(
                fieldName + " contains invalid characters. Only letters, spaces, hyphens and apostrophes are allowed"
            );
        }
    }

    /**
     * Валидация username
     */
    public void validateUsername(String username) {
        if (!StringUtils.hasText(username)) {
            throw new ValidationException("Username is required");
        }

        if (username.length() < 3) {
            throw new ValidationException("Username must be at least 3 characters long");
        }

        if (username.length() > 50) {
            throw new ValidationException("Username is too long (max 50 characters)");
        }

        // Проверка на допустимые символы
        if (!username.matches("^[a-zA-Z0-9._-]+$")) {
            throw new ValidationException(
                "Username can only contain letters, numbers, dots, hyphens and underscores"
            );
        }

        // Проверка, что не начинается с точки или дефиса
        if (username.startsWith(".") || username.startsWith("-") || username.startsWith("_")) {
            throw new ValidationException(
                "Username cannot start with a dot, hyphen or underscore"
            );
        }
    }

    /**
     * Проверка уникальности username
     */
    public void checkUsernameUniqueness(String username, boolean exists) {
        if (exists) {
            throw new ValidationException.DuplicateDataException("username", username);
        }
    }

    /**
     * Проверка уникальности email
     */
    public void checkEmailUniqueness(String email, boolean exists) {
        if (exists) {
            throw new ValidationException.DuplicateDataException("email", email);
        }
    }

    public void validateForDeletion(User user, User currentUser) {
        if (user.getId().equals(currentUser.getId())) {
            throw new ValidationException("Cannot delete your own account");
        }

        if (!user.getCards().isEmpty()) {
            throw new ValidationException(
                "Cannot delete user with active cards. Delete cards first."
            );
        }
    }
}