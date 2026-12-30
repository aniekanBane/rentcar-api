package com.rentcar.web.validators;

import java.time.Clock;
import java.time.Year;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;

public class CurrentYearValidator implements ConstraintValidator<CurrentYear, Integer> {

    private int offset;

    @Override
    public void initialize(CurrentYear constraintAnnotation) {
        this.offset = constraintAnnotation.offset();
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Null values are considered valid
        }

        int maxYear = Year.now(Clock.systemUTC()).getValue() + offset;
        if (value <= maxYear) return true;

        context.unwrap(HibernateConstraintValidatorContext.class).addMessageParameter("maxYear", maxYear);
        return false;
    }
}
