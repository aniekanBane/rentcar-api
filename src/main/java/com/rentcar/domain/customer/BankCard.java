package com.rentcar.domain.customer;

import java.time.YearMonth;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.exceptions.DomainException;

/**
 * Represents a tokenized bank card associated with a customer.
 *
 * @implNote Never stores raw card numbers (PAN) or security codes (CVV). Only a payment-provider token, the last four
 *     digits, card type, and expiration month are persisted. Columns are nullable at the schema level so this
 *     embeddable can be optional on {@link Customer}.
 */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BankCard {

    public static final int TOKEN_MAX_LENGTH = 255;
    public static final int LAST4_LENGTH = 4;
    private static final Pattern LAST4_PATTERN = Pattern.compile("^\\d{4}$");

    @Column(name = "bank_card_token", length = TOKEN_MAX_LENGTH)
    private String token;

    @Column(name = "bank_card_last4", length = LAST4_LENGTH)
    private String last4;

    @Enumerated(EnumType.STRING)
    @Column(name = "bank_card_type")
    private BankCardType type;

    @Column(name = "bank_card_expiry", length = 7)
    private YearMonth expiry;

    /**
     * Constructs a {@link BankCard} instance after validating and normalizing the inputs.
     *
     * @param token the payment-provider token representing the card
     * @param last4 the last 4 digits of the card number
     * @param type the card type
     * @param expiry the expiration year and month
     * @throws DomainException if any of the parameters are invalid
     */
    public BankCard(String token, String last4, BankCardType type, YearMonth expiry) {
        this.token = validateToken(token);
        this.last4 = validateLast4(last4);
        this.type = validateType(type);
        this.expiry = validateExpiry(expiry);
    }

    /**
     * Checks whether this bank card is valid (not expired) at the given month.
     *
     * @param currentMonth the reference year-month to check against
     * @return {@code true} if {@code expiry} is equal to or after {@code currentMonth}, {@code false} otherwise
     */
    public boolean isValidAt(YearMonth currentMonth) {
        DomainAssert.notNull(currentMonth, BankCardErrorCode.INVALID_EXPIRY, "Reference month", null);
        return !this.expiry.isBefore(currentMonth);
    }

    /**
     * Returns a masked string representation of this bank card.
     *
     * @return a masked string such as {@code "VISA ****4242 (exp 2028-12)"}
     */
    @Override
    public String toString() {
        return String.format("%s ****%s (exp %s)", this.type, this.last4, this.expiry);
    }

    private static String validateToken(String token) {
        final String paramName = "Bank card token";
        var trimmed = token == null ? null : token.trim();

        DomainAssert.notEmpty(trimmed, BankCardErrorCode.INVALID_TOKEN, paramName, null);
        DomainAssert.hasMaxLength(trimmed, TOKEN_MAX_LENGTH, BankCardErrorCode.INVALID_TOKEN, paramName, null);

        return trimmed;
    }

    private static String validateLast4(String last4) {
        final String paramName = "Bank card last 4 digits";
        var trimmed = last4 == null ? null : last4.trim();

        DomainAssert.notEmpty(trimmed, BankCardErrorCode.INVALID_LAST4, paramName, null);
        DomainAssert.hasExactLength(trimmed, LAST4_LENGTH, BankCardErrorCode.INVALID_LAST4, paramName, null);
        DomainAssert.condition(
                LAST4_PATTERN.matcher(trimmed).matches(),
                BankCardErrorCode.INVALID_LAST4,
                paramName + " must consist of 4 digits.");

        return trimmed;
    }

    private static BankCardType validateType(BankCardType type) {
        final String paramName = "Bank card type";
        DomainAssert.notNull(type, BankCardErrorCode.INVALID_TYPE, paramName, null);

        return type;
    }

    private static YearMonth validateExpiry(YearMonth expiry) {
        final String paramName = "Bank card expiry";
        DomainAssert.notNull(expiry, BankCardErrorCode.INVALID_EXPIRY, paramName, null);

        return expiry;
    }
}
