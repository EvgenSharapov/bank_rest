package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;

public class AuthenticationException extends BaseException {

  public AuthenticationException(String message) {
    super(HttpStatus.UNAUTHORIZED, "AUTH_ERROR", message);
  }

  public AuthenticationException(String message, Throwable cause) {
    super(HttpStatus.UNAUTHORIZED, "AUTH_ERROR", message, cause);
  }

  public static class InvalidCredentialsException extends AuthenticationException {
    public InvalidCredentialsException() {
      super("Invalid username or password");
    }
  }

  public static class TokenExpiredException extends AuthenticationException {
    public TokenExpiredException() {
      super("Authentication token has expired");
    }
  }

  public static class InvalidTokenException extends AuthenticationException {
    public InvalidTokenException() {
      super("Invalid authentication token");
    }
  }

  public static class UserDisabledException extends AuthenticationException {
    public UserDisabledException() {
      super("User account is disabled");
    }
  }

  public static class UserLockedException extends AuthenticationException {
    public UserLockedException() {
      super("User account is locked");
    }
  }

  public static class NotAuthenticatedException extends AuthenticationException {
    public NotAuthenticatedException() {
      super("User not authenticated. Please log in.");
    }
  }
}
