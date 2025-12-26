package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;

public class CardException extends BaseException {

    public CardException(String message) {
        super(HttpStatus.BAD_REQUEST, "CARD_ERROR", message);
    }

    public static class CardCreationException extends CardException {
        public CardCreationException(String reason) {
            super(String.format("Failed to create card: %s", reason));
        }
    }

    public static class CardStatusChangeException extends CardException {
        public CardStatusChangeException(String currentStatus, String newStatus) {
            super(String.format("Cannot change card status from %s to %s",
                currentStatus, newStatus));
        }
    }

    public static class CardDeletionException extends CardException {
        public CardDeletionException(String reason) {
            super(String.format("Cannot delete card: %s", reason));
        }
    }

    public static class CardEncryptionException extends CardException {
        public CardEncryptionException() {
            super("Failed to encrypt/decrypt card data");
        }
    }
}
