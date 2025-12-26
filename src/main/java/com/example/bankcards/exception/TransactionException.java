package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;

public class TransactionException extends BaseException {

    public TransactionException(String message) {
        super(HttpStatus.BAD_REQUEST, "TRANSACTION_ERROR", message);
    }

    public static class TransactionProcessingException extends TransactionException {
        public TransactionProcessingException(String reason) {
            super(String.format("Transaction processing failed: %s", reason));
        }
    }

    public static class TransactionCancellationException extends TransactionException {
        public TransactionCancellationException(String reason) {
            super(String.format("Cannot cancel transaction: %s", reason));
        }
    }

    public static class InvalidTransactionAmountException extends TransactionException {
        public InvalidTransactionAmountException() {
            super("Transaction amount must be positive");
        }
    }

    public static class TransactionLimitExceededException extends TransactionException {
        public TransactionLimitExceededException() {
            super("Transaction amount exceeds the allowed limit");
        }
    }
}
