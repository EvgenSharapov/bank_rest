package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends BaseException {

    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }

    public static class UserNotFoundException extends NotFoundException {
        public UserNotFoundException(Long userId) {
            super(String.format("User not found with id: %d", userId));
        }

        public UserNotFoundException(String username) {
            super(String.format("User not found with username: %s", username));
        }
    }

    public static class CardNotFoundException extends NotFoundException {
        public CardNotFoundException(Long cardId) {
            super(String.format("Card not found with id: %d", cardId));
        }

        public CardNotFoundException(String cardNumber) {
            super(String.format("Card not found with number: %s", cardNumber));
        }
    }

    public static class TransactionNotFoundException extends NotFoundException {
        public TransactionNotFoundException(Long transactionId) {
            super(String.format("Transaction not found with id: %d", transactionId));
        }

        public TransactionNotFoundException(String transactionUuid) {
            super(String.format("Transaction not found with uuid: %s", transactionUuid));
        }
    }

    public static class RoleNotFoundException extends NotFoundException {
        public RoleNotFoundException(String roleName) {
            super(String.format("Role not found: %s", roleName));
        }
    }
}
