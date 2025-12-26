package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;

public class AuthorizationException extends BaseException {

    public AuthorizationException(String message) {
        super(HttpStatus.FORBIDDEN, "AUTHZ_ERROR", message);
    }

    public static class InsufficientPermissionsException extends AuthorizationException {
        public InsufficientPermissionsException() {
            super("Insufficient permissions to perform this action");
        }
    }

    public static class RoleRequiredException extends AuthorizationException {
        public RoleRequiredException(String role) {
            super(String.format("Role '%s' is required to perform this action", role));
        }
    }

    public static class AccessDeniedException extends AuthorizationException {
        public AccessDeniedException(String resource) {
            super(String.format("Access denied to resource: %s", resource));
        }
    }

    public static class NotCardOwnerException extends AuthorizationException {
        public NotCardOwnerException() {
            super("You are not the owner of this card");
        }
    }
}
