package com.rentcar.domain.shared.exceptions;

import java.util.Objects;

/** Custom exception class for domain-related errors. */
public class DomainException extends RuntimeException {

    public static final String DEFAULT_ERROR_CODE = "errors.domain";

    private final String errorCode;

    public DomainException(String message) {
        this(DEFAULT_ERROR_CODE, message);
    }

    public DomainException(String message, Throwable cause) {
        this(DEFAULT_ERROR_CODE, message, cause);
    }

    public DomainException(String errorCode, String message) {
        super(Objects.requireNonNull(message, "message must not be null"));
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode must not be null");
    }

    public DomainException(String errorCode, String message, Throwable cause) {
        super(Objects.requireNonNull(message, "message must not be null"), cause);
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode must not be null");
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getTitle() {
        return "Domain Rule Violation";
    }
}
