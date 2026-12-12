package com.rentcar.domain.shared;

import java.time.YearMonth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.jspecify.annotations.Nullable;

/** JPA {@link AttributeConverter} for persisting {@link YearMonth} values as ISO-8601 {@code YYYY-MM} strings. */
@Converter(autoApply = true)
public class YearMonthConverter implements AttributeConverter<@Nullable YearMonth, @Nullable String> {

    @Override
    public @Nullable String convertToDatabaseColumn(@Nullable YearMonth attribute) {
        return attribute == null ? null : attribute.toString();
    }

    @Override
    public @Nullable YearMonth convertToEntityAttribute(@Nullable String dbData) {
        return dbData == null ? null : YearMonth.parse(dbData);
    }
}
