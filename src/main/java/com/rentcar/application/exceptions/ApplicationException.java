package com.rentcar.application.exceptions;

import java.util.Objects;

/** Base class for all application-specific errors. */
public abstract class ApplicationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;

    /**
     * Constructs a new instance of {@code ApplicationException}.
     *
     * @param errorCode a unique error code identifying the type of error
     * @param message a message describing the details of the error
     */
    protected ApplicationException(String errorCode, String message) {
        super(Objects.requireNonNull(message, "message must not be null"));
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode must not be null");
    }

    /**
     * Returns the unique error code identifying the type of error.
     *
     * @return the unique error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Returns the title for the error.
     *
     * @return the title for the error
     */
    public abstract String getTitle();
}
