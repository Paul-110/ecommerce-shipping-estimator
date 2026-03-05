package com.example.shipping.shipping;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiniVanStrategyTest {

    private MiniVanStrategy miniVanStrategy;

    @BeforeEach
    void setUp() {
        miniVanStrategy = new MiniVanStrategy();
    }

    @ParameterizedTest
    @CsvSource({
            "10.0, 5.0, 125.0", // 10 km * 5 kg * 2.5 Rs/km/kg = 125.0
            "50.0, 10.0, 1250.0", // 50 km * 10 kg * 2.5 Rs/km/kg = 1250.0
            "100.0, 2.5, 625.0", // 100 km * 2.5 kg * 2.5 Rs/km/kg = 625.0
            "0.0, 10.0, 0.0" // Edge case: 0 distance should be 0 charge
    })
    void calculateCharge_shouldReturnCorrectAmount(double distance, double weight, double expectedCharge) {
        // Act
        double actualCharge = miniVanStrategy.calculateCharge(distance, weight);

        // Assert
        assertEquals(expectedCharge, actualCharge, 0.01, "Calculated charge should match expected for MiniVanStrategy");
    }

    @Test
    void getTransportMode_shouldReturnMiniVan() {
        // Assert
        assertEquals("MINI_VAN", miniVanStrategy.getTransportMode(), "Transport mode should be exactly 'MINI_VAN'");
    }

    @ParameterizedTest
    @CsvSource({
            "1.0, 1.0",
            "100.0, 50.0",
            "50.5, 12.3"
    })
    void calculateCharge_shouldAlwaysBePositive(double distance, double weight) {
        // Act
        double actualCharge = miniVanStrategy.calculateCharge(distance, weight);

        // Assert
        assertTrue(actualCharge > 0, "Charge must be strictly greater than 0 for positive distance and weight");
    }
}
