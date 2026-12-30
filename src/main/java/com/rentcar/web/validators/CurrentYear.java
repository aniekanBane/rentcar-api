package com.rentcar.web.validators;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Custom validation annotation to ensure that a given year is not greater than the current year plus an optional
 * offset.
 *
 * <p>This annotation can be applied to fields, method parameters, and record components of type {@code Integer}.
 *
 * @see {@link CurrentYearValidator} for the validation logic.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CurrentYearValidator.class)
public @interface CurrentYear {

    /**
     * The offset to apply to the current year when validating the annotated value. For example, if the offset is set to
     * 1, the annotated value can be at most one year greater than the current year.
     *
     * @return the offset to apply to the current year
     */
    int offset() default 0;

    String message() default "must not be greater than {maxYear}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
