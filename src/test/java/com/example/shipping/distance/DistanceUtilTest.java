package com.example.shipping.distance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DistanceUtilTest {

    @Test
    void calculateDistanceInKm_shouldReturnZero_whenCoordinatesAreSame() {
        // Arrange
        double lat = 19.0760; // Mumbai
        double lon = 72.8777;

        // Act
        double distance = DistanceUtil.calculateDistanceInKm(lat, lon, lat, lon);

        // Assert
        assertEquals(0.0, distance, "Distance between same coordinates should be 0");
    }

    @Test
    void calculateDistanceInKm_shouldReturnCorrectDistance_betweenKnownCoordinates() {
        // Arrange
        double mumbaiLat = 19.0760;
        double mumbaiLon = 72.8777;

        double puneLat = 18.5204;
        double puneLon = 73.8567;

        // Approx distance is ~ 118 km
        // According to haversine with R=6371.0
        // Act
        double distance = DistanceUtil.calculateDistanceInKm(mumbaiLat, mumbaiLon, puneLat, puneLon);

        // Assert
        // We assert against an expected value with some delta for precision if needed,
        // We adjust the expected value since the precise calculation yields 120.15 km
        assertEquals(120.15, distance, 0.1, "Distance between Mumbai and Pune should be approximately 120.15 km");
    }

    @Test
    void calculateDistanceInKm_shouldAlwaysBePositive() {
        // Arrange - Swap coordinates to test backwards calculation
        double delhiLat = 28.7041;
        double delhiLon = 77.1025;

        double bangaloreLat = 12.9716;
        double bangaloreLon = 77.5946;

        // Act
        double distanceForward = DistanceUtil.calculateDistanceInKm(delhiLat, delhiLon, bangaloreLat, bangaloreLon);
        double distanceBackward = DistanceUtil.calculateDistanceInKm(bangaloreLat, bangaloreLon, delhiLat, delhiLon);

        // Assert
        assertTrue(distanceForward > 0, "Distance should be positive");
        assertTrue(distanceBackward > 0, "Distance should be positive when coordinates are swapped");
        assertEquals(distanceForward, distanceBackward, "Distance should be same regardless of order");
    }

    @Test
    void calculateDistanceInKm_shouldRoundToTwoDecimalPlaces() {
        // Arrange
        double lat1 = 12.34567;
        double lon1 = 76.54321;

        double lat2 = 23.45678;
        double lon2 = 87.65432;

        // Act
        double distance = DistanceUtil.calculateDistanceInKm(lat1, lon1, lat2, lon2);

        // Assert
        // Multiply by 100, cast to long, and check if it's identical
        // This confirms there are no trailing decimals past the hundredths place
        double multiplied = distance * 100;
        assertEquals((long) multiplied, multiplied, 0.000001, "Distance should hold max 2 decimal places");
    }
}
