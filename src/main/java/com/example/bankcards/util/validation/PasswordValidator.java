package com.example.bankcards.util.validation;

import com.example.bankcards.exception.ValidationException;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
public class PasswordValidator {

    private static final Pattern PASSWORD_PATTERN =
        Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$");

    /**
     * Валидация пароля при смене
     */
    public void validatePasswordChange(String oldPassword, String newPassword, String currentHashedPassword) {
        validateNotEmpty(oldPassword, newPassword);
        validateNotSame(oldPassword, newPassword);
        validateLength(newPassword);
        validateStrength(newPassword);
    }

    /**
     * Валидация пароля при создании пользователя
     */
    public void validatePasswordForCreation(String password) {
        if (!StringUtils.hasText(password)) {
            throw new ValidationException("Password is required");
        }
        validateLength(password);
        validateStrength(password);
    }

    /**
     * Проверка, что пароли не пустые
     */
    private void validateNotEmpty(String oldPassword, String newPassword) {
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new ValidationException("Password cannot be empty");
        }
    }

    /**
     * Проверка, что новый пароль отличается от старого
     */
    private void validateNotSame(String oldPassword, String newPassword) {
        if (oldPassword.equals(newPassword)) {
            throw new ValidationException("New password must be different from old password");
        }
    }

    /**
     * Проверка минимальной длины
     */
    private void validateLength(String password) {
        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters long");
        }
    }

    /**
     * Проверка сложности пароля
     */
    private void validateStrength(String password) {
        // Минимальная сложность: хотя бы одна цифра и одна буква
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasLetter = password.matches(".*[a-zA-Z].*");

        if (!hasDigit || !hasLetter) {
            throw new ValidationException(
                "Password must contain at least one digit and one letter"
            );
        }

        // Дополнительно: специальные символы (опционально)
        boolean hasSpecialChar = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        if (!hasSpecialChar) {
            log.warn("Weak password: no special characters");
            // Можно сделать warning, но не блокировать
        }
    }

    /**
     * Проверка соответствия хэшированного пароля
     */
    public void validateOldPassword(String rawPassword, String hashedPassword, PasswordEncoder passwordEncoder) {
        if (!passwordEncoder.matches(rawPassword, hashedPassword)) {
            throw new ValidationException("Old password is incorrect");
        }
    }
}
