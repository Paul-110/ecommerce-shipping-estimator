package com.example.shipping.shipping;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AeroplaneStrategyTest {

    private AeroplaneStrategy aeroplaneStrategy;

    @BeforeEach
    void setUp() {
        aeroplaneStrategy = new AeroplaneStrategy();
    }

    @ParameterizedTest
    @CsvSource({
            "501.0, 5.0, 25050.0", // 501 km * 5 kg * 10 Rs/km/kg = 25050.0
            "1000.0, 10.0, 100000.0", // 1000 km * 10 kg * 10 Rs/km/kg = 100000.0
            "2500.0, 2.5, 62500.0" // 2500 km * 2.5 kg * 10 Rs/km/kg = 62500.0
    })
    void calculateCharge_shouldReturnCorrectAmount(double distance, double weight, double expectedCharge) {
        // Act
        double actualCharge = aeroplaneStrategy.calculateCharge(distance, weight);

        // Assert
        assertEquals(expectedCharge, actualCharge, 0.01,
                "Calculated charge should match expected for AeroplaneStrategy");
    }

    @Test
    void getTransportMode_shouldReturnAeroplane() {
        // Assert
        assertEquals("AEROPLANE", aeroplaneStrategy.getTransportMode(), "Transport mode should be exactly 'AEROPLANE'");
    }

    @ParameterizedTest
    @CsvSource({
            "501.0, 1.0",
            "1200.0, 50.0",
            "5000.5, 12.3"
    })
    void calculateCharge_shouldAlwaysBePositive(double distance, double weight) {
        // Act
        double actualCharge = aeroplaneStrategy.calculateCharge(distance, weight);

        // Assert
        assertTrue(actualCharge > 0, "Charge must be strictly greater than 0 for positive distance and weight");
    }
}
