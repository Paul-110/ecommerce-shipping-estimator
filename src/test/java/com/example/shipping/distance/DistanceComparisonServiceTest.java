package com.example.shipping.distance;

import com.example.shipping.distance.dto.DistanceComparisonResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DistanceComparisonServiceTest {

    @Mock
    private DistanceStrategy strategy1;
    @Mock
    private DistanceStrategy strategy2;

    private DistanceComparisonService distanceComparisonService;

    @BeforeEach
    void setUp() {
        distanceComparisonService = new DistanceComparisonService(List.of(strategy1, strategy2));
    }

    @Test
    void testCompareDistances() {
        double lat1 = 10.0, lon1 = 20.0, lat2 = 11.0, lon2 = 21.0;

        when(strategy1.getStrategyName()).thenReturn("Strategy 1");
        when(strategy1.calculateDistance(lat1, lon1, lat2, lon2)).thenReturn(100.0);

        when(strategy2.getStrategyName()).thenReturn("Strategy 2");
        when(strategy2.calculateDistance(lat1, lon1, lat2, lon2)).thenReturn(130.0);

        DistanceComparisonResponseDTO response = distanceComparisonService.compareDistances(lat1, lon1, lat2, lon2);

        assertNotNull(response);
        assertEquals(2, response.getComparisons().size());
        assertEquals("Strategy 1", response.getComparisons().get(0).getStrategyName());
        assertEquals(100.0, response.getComparisons().get(0).getDistanceKm());
        assertEquals("Strategy 2", response.getComparisons().get(1).getStrategyName());
        assertEquals(130.0, response.getComparisons().get(1).getDistanceKm());
    }
}
