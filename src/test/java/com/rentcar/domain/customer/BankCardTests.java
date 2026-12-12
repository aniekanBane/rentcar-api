package com.rentcar.domain.customer;

import java.time.YearMonth;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link BankCard}. */
class BankCardTests {

    private static final String VALID_TOKEN = "tok_visa_123456";
    private static final String VALID_LAST4 = "4242";
    private static final BankCardType VALID_TYPE = BankCardType.VISA;
    private static final YearMonth VALID_EXPIRY = YearMonth.of(2028, 12);

    private static Stream<String> invalidTokens() {
        return Stream.of(null, "", "   ", "\t\n", "a".repeat(BankCard.TOKEN_MAX_LENGTH + 1));
    }

    @Test
    void constructorShouldSetAndTrimFieldsWhenValid() {
        // Arrange & Act
        var card = new BankCard("  " + VALID_TOKEN + "  ", "  " + VALID_LAST4 + "  ", VALID_TYPE, VALID_EXPIRY);

        // Assert
        assertThat(card.getToken()).isEqualTo(VALID_TOKEN);
        assertThat(card.getLast4()).isEqualTo(VALID_LAST4);
        assertThat(card.getType()).isEqualTo(VALID_TYPE);
        assertThat(card.getExpiry()).isEqualTo(VALID_EXPIRY);
    }

    @Test
    void constructorShouldAllowTokenAtMaxLength() {
        // Arrange
        String maxToken = "a".repeat(BankCard.TOKEN_MAX_LENGTH);

        // Act
        var card = new BankCard(maxToken, VALID_LAST4, VALID_TYPE, VALID_EXPIRY);

        // Assert
        assertThat(card.getToken()).hasSize(BankCard.TOKEN_MAX_LENGTH);
    }

    @ParameterizedTest
    @MethodSource("invalidTokens")
    void constructorShouldThrowWhenTokenIsInvalid(String invalidToken) {
        // Act & Assert
        assertThatThrownBy(() -> new BankCard(invalidToken, VALID_LAST4, VALID_TYPE, VALID_EXPIRY))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(BankCardErrorCode.INVALID_TOKEN);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "123", "12345", "abcd", "12a4"})
    void constructorShouldThrowWhenLast4IsInvalid(String invalidLast4) {
        // Act & Assert
        assertThatThrownBy(() -> new BankCard(VALID_TOKEN, invalidLast4, VALID_TYPE, VALID_EXPIRY))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(BankCardErrorCode.INVALID_LAST4);
    }

    @Test
    void constructorShouldThrowWhenTypeIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> new BankCard(VALID_TOKEN, VALID_LAST4, null, VALID_EXPIRY))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(BankCardErrorCode.INVALID_TYPE);
    }

    @Test
    void constructorShouldThrowWhenExpiryIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> new BankCard(VALID_TOKEN, VALID_LAST4, VALID_TYPE, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(BankCardErrorCode.INVALID_EXPIRY);
    }

    @ParameterizedTest
    @CsvSource({"2028-11, true", "2028-12, true", "2029-01, false"})
    void isValidAtShouldCheckExpirationMonth(YearMonth referenceMonth, boolean expected) {
        // Arrange
        var card = new BankCard(VALID_TOKEN, VALID_LAST4, VALID_TYPE, VALID_EXPIRY);

        // Act & Assert
        assertThat(card.isValidAt(referenceMonth)).isEqualTo(expected);
    }

    @Test
    void isValidAtShouldThrowWhenReferenceMonthIsNull() {
        // Arrange
        var card = new BankCard(VALID_TOKEN, VALID_LAST4, VALID_TYPE, VALID_EXPIRY);

        // Act & Assert
        assertThatThrownBy(() -> card.isValidAt(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(BankCardErrorCode.INVALID_EXPIRY);
    }

    @Test
    void toStringShouldMaskToken() {
        // Arrange
        var card = new BankCard(VALID_TOKEN, VALID_LAST4, VALID_TYPE, VALID_EXPIRY);

        // Act & Assert
        assertThat(card).hasToString("VISA ****4242 (exp 2028-12)");
        assertThat(card.toString()).doesNotContain(VALID_TOKEN);
    }

    @Test
    void equalsShouldCompareByValue() {
        // Arrange
        var first = new BankCard(" " + VALID_TOKEN + " ", VALID_LAST4, VALID_TYPE, VALID_EXPIRY);
        var second = new BankCard(VALID_TOKEN, " " + VALID_LAST4 + " ", VALID_TYPE, VALID_EXPIRY);

        // Assert
        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }
}
