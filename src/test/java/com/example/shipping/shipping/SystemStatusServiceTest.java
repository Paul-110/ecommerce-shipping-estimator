package com.example.shipping.shipping;

import com.example.shipping.order.OrderRepository;
import com.example.shipping.shipping.dto.SystemStatusResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemStatusServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private SystemStatusService systemStatusService;

    @BeforeEach
    void setUp() {
        systemStatusService.init();
    }

    @Test
    void testGetSystemStatus() {
        when(orderRepository.count()).thenReturn(1500L);
        when(orderRepository.getAverageShippingCharge()).thenReturn(24.5678);

        SystemStatusResponseDTO response = systemStatusService.getSystemStatus();

        assertNotNull(response);
        assertEquals(1500L, response.getTotalOrdersProcessed());
        assertEquals(24.57, response.getAverageShippingCharge(), 0.001);

        // Check map
        assertNotNull(response.getExternalDependencyHealth());
        assertTrue(response.getExternalDependencyHealth().containsKey("PaymentGateway"));
        assertEquals("UP", response.getExternalDependencyHealth().get("PaymentGateway"));

        assertNotNull(response.getUptime());
    }

    @Test
    void testGetSystemStatus_NullAverage() {
        when(orderRepository.count()).thenReturn(0L);
        when(orderRepository.getAverageShippingCharge()).thenReturn(null);

        SystemStatusResponseDTO response = systemStatusService.getSystemStatus();

        assertNotNull(response);
        assertEquals(0L, response.getTotalOrdersProcessed());
        assertEquals(0.0, response.getAverageShippingCharge(), 0.001);
    }
}
