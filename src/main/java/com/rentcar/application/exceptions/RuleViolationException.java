package com.rentcar.application.exceptions;

/** An {@link ApplicationException} representing a business rule violation error. */
public final class RuleViolationException extends ApplicationException {
    public static final String DEFAULT_ERROR_CODE = "errors.rule_violation";

    public RuleViolationException(String message) {
        this(DEFAULT_ERROR_CODE, message);
    }

    public RuleViolationException(String errorCode, String message) {
        super(errorCode, message);
    }

    @Override
    public String getTitle() {
        return "Rule Violation";
    }
}
