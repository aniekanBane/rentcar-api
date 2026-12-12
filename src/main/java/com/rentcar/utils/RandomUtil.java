package com.rentcar.utils;

import java.util.Random;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Utility class for generating random values. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RandomUtil {

    private static final Random rng = new Random();

    /** Provides utility methods for generating random strings. */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class StringGen {

        private static final String ALPHA_CHARS_UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        private static final String ALPHA_CHARS_LOWER = "abcdefghijklmnopqrstuvwxyz";
        private static final String ALPHA_CHARS = ALPHA_CHARS_UPPER + ALPHA_CHARS_LOWER;
        private static final String NUMERIC_CHARS = "0123456789";
        private static final int DEFAULT_LENGTH = 8;

        /**
         * Generates a random string of the specified length containing only alphanumeric characters.
         *
         * @implNote By default, the generated string will be {@value #DEFAULT_LENGTH} characters long.
         */
        public static String generateAlphaNumericString() {
            return generateAlphaNumericString(DEFAULT_LENGTH);
        }

        /**
         * Generates a random string of the specified length containing only alphanumeric characters.
         *
         * @param length the desired length of the generated string
         */
        public static String generateAlphaNumericString(int length) {
            final String chars = ALPHA_CHARS + NUMERIC_CHARS;
            return generateString(length, chars);
        }

        /**
         * Generates a random string of the specified length containing only alphabetic characters.
         *
         * @implNote By default, the generated string will be {@value #DEFAULT_LENGTH} characters long.
         */
        public static String generateAlphaString() {
            return generateAlphaString(DEFAULT_LENGTH);
        }

        /**
         * Generates a random string of the specified length containing only alphabetic characters.
         *
         * @param length the desired length of the generated string
         */
        public static String generateAlphaString(int length) {
            return generateString(length, ALPHA_CHARS);
        }

        private static String generateString(int length, String chars) {
            StringBuilder sb = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                int index = rng.nextInt(chars.length());
                sb.append(chars.charAt(index));
            }

            return sb.toString();
        }
    }
}
