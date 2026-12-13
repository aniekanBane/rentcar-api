package com.rentcar.application.exceptions;

/** An {@link ApplicationException} representing a state conflict error. */
public final class ConflictException extends ApplicationException {

    public static final String DEFAULT_ERROR_CODE = "errors.conflict";

    public ConflictException(String message) {
        this(DEFAULT_ERROR_CODE, message);
    }

    public ConflictException(String errorCode, String message) {
        super(errorCode, message);
    }

    @Override
    public String getTitle() {
        return "Conflict";
    }
}
