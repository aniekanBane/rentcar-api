package com.rentcar.application.exceptions;

/** An {@link ApplicationException} representing a resource not found error. */
public final class NotFoundException extends ApplicationException {
    public static final String DEFAULT_ERROR_CODE = "errors.not_found";

    public NotFoundException(String message) {
        this(DEFAULT_ERROR_CODE, message);
    }

    public NotFoundException(String errorCode, String message) {
        super(errorCode, message);
    }

    @Override
    public String getTitle() {
        return "Resource Not Found";
    }
}
