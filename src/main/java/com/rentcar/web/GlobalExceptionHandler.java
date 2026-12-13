package com.rentcar.web;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.rentcar.application.exceptions.ConflictException;
import com.rentcar.application.exceptions.NotFoundException;
import com.rentcar.application.exceptions.RuleViolationException;
import com.rentcar.domain.shared.exceptions.DomainException;

@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ConflictException.class)
    ProblemDetail handleConflictException(ConflictException ex) {
        return createProblemDetail(HttpStatus.CONFLICT, ex.getTitle(), ex.getMessage(), ex.getErrorCode());
    }

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail handleNotFoundException(NotFoundException ex) {
        return createProblemDetail(HttpStatus.NOT_FOUND, ex.getTitle(), ex.getMessage(), ex.getErrorCode());
    }

    @ExceptionHandler(RuleViolationException.class)
    ProblemDetail handleRuleViolationException(RuleViolationException ex) {
        return createProblemDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getTitle(), ex.getMessage(), ex.getErrorCode());
    }

    @ExceptionHandler(DomainException.class)
    ProblemDetail handleDomainException(DomainException ex) {
        return createProblemDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getTitle(), ex.getMessage(), ex.getErrorCode());
    }

    private ProblemDetail createProblemDetail(HttpStatus status, String title, String detail, String errorCode) {
        var problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        problemDetail.setProperty("errorCode", errorCode);

        String traceId = MDC.get("traceId");
        if (traceId != null && !traceId.isBlank()) {
            problemDetail.setProperty("traceId", traceId);
        }

        return problemDetail;
    }
}
