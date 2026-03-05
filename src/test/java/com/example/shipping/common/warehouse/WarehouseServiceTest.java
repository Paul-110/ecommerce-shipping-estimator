package com.example.shipping.common.warehouse;

import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.exception.WarehouseNotFoundException;
import com.example.shipping.common.repository.WarehouseRepository;
import com.example.shipping.distance.DistanceUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class WarehouseServiceTest {

    @InjectMocks
    private WarehouseService warehouseService;

    @Mock
    private WarehouseRepository warehouseRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findNearestWarehouse_ShouldReturnNearestWarehouseBasedOnDistanceUtil() {
        // Arrange
        // Seller location: Delhi
        double sellerLat = 28.7041;
        double sellerLon = 77.1025;

        // Warehouse 1: Mumbai (Far)
        Warehouse w1 = Warehouse.builder().id(1L).name("Mumbai Hub").latitude(19.0760).longitude(72.8777).build();

        // Warehouse 2: Gurgaon (Near Delhi)
        Warehouse w2 = Warehouse.builder().id(2L).name("Gurgaon Hub").latitude(28.4595).longitude(77.0266).build();

        // Warehouse 3: Bangalore (Farthest)
        Warehouse w3 = Warehouse.builder().id(3L).name("Bangalore Hub").latitude(12.9716).longitude(77.5946).build();

        when(warehouseRepository.findAll()).thenReturn(List.of(w1, w2, w3));

        // Act
        Warehouse nearestWarehouse = warehouseService.findNearestWarehouse(sellerLat, sellerLon);

        // Assert
        assertEquals(w2.getId(), nearestWarehouse.getId(), "Should return Gurgaon hub as nearest");
        assertEquals("Gurgaon Hub", nearestWarehouse.getName());
    }

    @Test
    void findNearestWarehouse_RepositoryEmpty_ShouldThrowWarehouseNotFoundException() {
        // Arrange
        double sellerLat = 28.7041;
        double sellerLon = 77.1025;

        when(warehouseRepository.findAll()).thenReturn(Collections.emptyList());

        // Act & Assert
        WarehouseNotFoundException exception = assertThrows(WarehouseNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(sellerLat, sellerLon),
                "Should throw WarehouseNotFoundException if no warehouses exist in DB");

        assertEquals("No warehouses found in the system.", exception.getMessage());
    }
}
