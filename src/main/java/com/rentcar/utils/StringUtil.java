package com.rentcar.utils;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Provides utility methods for string operations. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StringUtil {

    /**
     * Checks if a string is {@code null} or empty.
     *
     * @param str the string to check
     * @return {@code true} if the string is {@code null} or empty, {@code false} otherwise
     */
    public static boolean isNullOrEmpty(@Nullable String str) {
        return str == null || str.isEmpty();
    }

    /**
     * Checks if a string is {@code null} or blank (only whitespace characters).
     *
     * @param str the string to check
     * @return {@code true} if the string is {@code null} or blank, {@code false} otherwise
     */
    public static boolean isNullOrBlank(@Nullable String str) {
        return str == null || str.isBlank();
    }

    /**
     * Escapes a string for use in a LIKE clause.
     *
     * @param pattern the string to escape
     * @return the escaped string
     */
    public static String escapeLikePattern(String pattern) {
        return pattern.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
