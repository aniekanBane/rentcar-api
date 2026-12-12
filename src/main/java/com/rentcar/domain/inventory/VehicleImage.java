package com.rentcar.domain.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.utils.StringUtil;

/** Represents an image of a {@link Vehicle}. */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VehicleImage {

    public static final int LOCATION_MAX_LENGTH = 255;
    public static final int ALT_TEXT_MAX_LENGTH = 128;

    @Column(nullable = false, length = LOCATION_MAX_LENGTH)
    private String location;

    @EqualsAndHashCode.Exclude
    @Column(length = ALT_TEXT_MAX_LENGTH)
    private @Nullable String altText;

    public VehicleImage(String location, @Nullable String altText) {
        this.location = validateLocation(location);
        this.altText = validateAltText(altText);
    }

    public void updateAltText(@Nullable String altText) {
        this.altText = validateAltText(altText);
    }

    private static String validateLocation(String location) {
        final String paramName = "Vehicle image location";
        var trimmed = location == null ? null : location.trim();

        DomainAssert.notEmpty(trimmed, VehicleImageErrorCode.INVALID_LOCATION, paramName, null);
        DomainAssert.hasMaxLength(
                trimmed, LOCATION_MAX_LENGTH, VehicleImageErrorCode.INVALID_LOCATION, paramName, null);

        return trimmed;
    }

    private static @Nullable String validateAltText(@Nullable String altText) {
        if (StringUtil.isNullOrBlank(altText)) {
            return null;
        }

        final String paramName = "Vehicle image alt text";
        var trimmed = altText.trim();

        DomainAssert.hasMaxLength(
                trimmed, ALT_TEXT_MAX_LENGTH, VehicleImageErrorCode.INVALID_ALT_TEXT, paramName, null);

        return trimmed;
    }
}
