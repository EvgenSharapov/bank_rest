package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends BaseException {

    public BusinessException(String message) {
        super(HttpStatus.CONFLICT, "BUSINESS_ERROR", message);
    }

    public BusinessException(String message, Throwable cause) {
        super(HttpStatus.CONFLICT, "BUSINESS_ERROR", message, cause);
    }

    public static class CardBlockedException extends BusinessException {
        public CardBlockedException() {
            super("Card is blocked and cannot be used for transactions");
        }
    }

    public static class CardExpiredException extends BusinessException {
        public CardExpiredException() {
            super("Card has expired and cannot be used");
        }
    }

    public static class TransactionFailedException extends BusinessException {
        public TransactionFailedException(String reason) {
            super(String.format("Transaction failed: %s", reason));
        }
    }

    public static class DailyLimitExceededException extends BusinessException {
        public DailyLimitExceededException() {
            super("Daily transaction limit exceeded");
        }
    }

    public static class SameAccountTransferException extends BusinessException {
        public SameAccountTransferException() {
            super("Cannot transfer to the same card");
        }
    }
}
