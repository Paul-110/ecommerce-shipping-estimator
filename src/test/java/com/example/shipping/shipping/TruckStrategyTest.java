package com.example.shipping.shipping;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TruckStrategyTest {

    private TruckStrategy truckStrategy;

    @BeforeEach
    void setUp() {
        truckStrategy = new TruckStrategy();
    }

    @ParameterizedTest
    @CsvSource({
            "150.0, 5.0, 3750.0", // 150 km * 5 kg * 5 Rs/km/kg = 3750.0
            "300.0, 10.0, 15000.0", // 300 km * 10 kg * 5 Rs/km/kg = 15000.0
            "500.0, 2.5, 6250.0" // 500 km * 2.5 kg * 5 Rs/km/kg = 6250.0
    })
    void calculateCharge_shouldReturnCorrectAmount(double distance, double weight, double expectedCharge) {
        // Act
        double actualCharge = truckStrategy.calculateCharge(distance, weight);

        // Assert
        assertEquals(expectedCharge, actualCharge, 0.01, "Calculated charge should match expected for TruckStrategy");
    }

    @Test
    void getTransportMode_shouldReturnTruck() {
        // Assert
        assertEquals("TRUCK", truckStrategy.getTransportMode(), "Transport mode should be exactly 'TRUCK'");
    }

    @ParameterizedTest
    @CsvSource({
            "101.0, 1.0",
            "250.0, 50.0",
            "499.9, 12.3"
    })
    void calculateCharge_shouldAlwaysBePositive(double distance, double weight) {
        // Act
        double actualCharge = truckStrategy.calculateCharge(distance, weight);

        // Assert
        assertTrue(actualCharge > 0, "Charge must be strictly greater than 0 for positive distance and weight");
    }
}
