package com.example.bankcards.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class BaseException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;
    private final Object[] args;

    protected BaseException(HttpStatus status, String message) {
        this(status, null, message, null);
    }

    protected BaseException(HttpStatus status, String errorCode, String message) {
        this(status, errorCode, message, null);
    }

    protected BaseException(HttpStatus status, String errorCode, String message, Object[] args) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.args = args;
    }

    protected BaseException(HttpStatus status, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
        this.args = null;
    }
}