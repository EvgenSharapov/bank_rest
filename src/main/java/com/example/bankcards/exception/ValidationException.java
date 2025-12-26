package com.example.bankcards.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Getter
public class ValidationException extends BaseException {

    private final Map<String, String> fieldErrors;

    public ValidationException(String message) {
        super(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
        this.fieldErrors = null;
    }

    public ValidationException(String message, Map<String, String> fieldErrors) {
        super(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
        this.fieldErrors = fieldErrors;
    }

    public static class InvalidCardNumberException extends ValidationException {
        public InvalidCardNumberException(String cardNumber) {
            super(String.format("Invalid card number: %s", cardNumber));
        }
    }

    public static class InvalidExpirationDateException extends ValidationException {
        public InvalidExpirationDateException() {
            super("Card expiration date must be in the future");
        }
    }

    public static class InvalidAmountException extends ValidationException {
        public InvalidAmountException(String message) {
            super(message);
        }
    }

    public static class InsufficientBalanceException extends ValidationException {
        public InsufficientBalanceException() {
            super("Insufficient funds to complete the transaction");
        }
    }

    public static class DuplicateDataException extends ValidationException {
        public DuplicateDataException(String field, String value) {
            super(String.format("%s '%s' already exists", field, value));
        }
    }
}
