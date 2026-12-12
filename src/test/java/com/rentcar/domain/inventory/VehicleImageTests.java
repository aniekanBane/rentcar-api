package com.rentcar.domain.inventory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link VehicleImage}. */
class VehicleImageTests {

    @Test
    void constructorShouldTrimFieldsAndNormalizeBlankAltTextToNull() {
        // Arrange & Act
        var imageWithAlt = new VehicleImage("  https://cdn.example.com/car.jpg  ", "  Front view  ");
        var imageWithoutAlt = new VehicleImage("https://cdn.example.com/car2.jpg", "   ");

        // Assert
        assertThat(imageWithAlt.getLocation()).isEqualTo("https://cdn.example.com/car.jpg");
        assertThat(imageWithAlt.getAltText()).isEqualTo("Front view");
        assertThat(imageWithoutAlt.getAltText()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void constructorShouldThrowWhenLocationIsNullOrBlank(String invalidLocation) {
        assertThatThrownBy(() -> new VehicleImage(invalidLocation, "Alt"))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleImageErrorCode.INVALID_LOCATION);
    }

    @Test
    void constructorShouldThrowWhenLocationExceedsMaxLength() {
        String tooLong = "a".repeat(VehicleImage.LOCATION_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new VehicleImage(tooLong, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleImageErrorCode.INVALID_LOCATION);
    }

    @Test
    void constructorShouldThrowWhenAltTextExceedsMaxLength() {
        String tooLong = "a".repeat(VehicleImage.ALT_TEXT_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new VehicleImage("https://cdn.example.com/car.jpg", tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleImageErrorCode.INVALID_ALT_TEXT);
    }

    @Test
    void updateAltTextShouldTrimNormalizeBlankToNullAndValidateLength() {
        // Arrange
        var image = new VehicleImage("https://cdn.example.com/car.jpg", "Initial");

        // Act & Assert
        image.updateAltText("  Updated  ");
        assertThat(image.getAltText()).isEqualTo("Updated");

        image.updateAltText("   ");
        assertThat(image.getAltText()).isNull();

        String tooLong = "a".repeat(VehicleImage.ALT_TEXT_MAX_LENGTH + 1);
        assertThatThrownBy(() -> image.updateAltText(tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleImageErrorCode.INVALID_ALT_TEXT);
    }

    @Test
    void equalsAndHashCodeShouldUseLocationOnly() {
        // Arrange
        var img1 = new VehicleImage("https://cdn.example.com/car.jpg", "Front");
        var img2 = new VehicleImage("https://cdn.example.com/car.jpg", "Side");
        var img3 = new VehicleImage("https://cdn.example.com/other.jpg", "Front");

        // Assert
        assertThat(img1).isEqualTo(img2).hasSameHashCodeAs(img2).isNotEqualTo(img3);
    }
}
