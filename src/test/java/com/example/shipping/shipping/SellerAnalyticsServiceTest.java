package com.example.shipping.shipping;

import com.example.shipping.order.OrderRepository;
import com.example.shipping.order.ShippingCostProjection;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.shipping.dto.SellerAnalyticsDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SellerAnalyticsServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private SellerAnalyticsService sellerAnalyticsService;

    @Test
    void testGetSellerAnalytics() {
        ShippingCostProjection proj1 = mock(ShippingCostProjection.class);
        when(proj1.getSpeed()).thenReturn(DeliverySpeed.STANDARD);
        when(proj1.getOrderCount()).thenReturn(5L);
        when(proj1.getTotalCost()).thenReturn(BigDecimal.valueOf(150.0));

        ShippingCostProjection proj2 = mock(ShippingCostProjection.class);
        when(proj2.getSpeed()).thenReturn(DeliverySpeed.EXPRESS);
        when(proj2.getOrderCount()).thenReturn(2L);
        when(proj2.getTotalCost()).thenReturn(BigDecimal.valueOf(100.0));

        when(orderRepository.findShippingCostsBySellerId(1L)).thenReturn(List.of(proj1, proj2));

        SellerAnalyticsDTO response = sellerAnalyticsService.getSellerAnalytics(1L);

        assertNotNull(response);
        assertEquals(1L, response.getSellerId());
        assertEquals(7L, response.getTotalOrders());
        assertEquals(BigDecimal.valueOf(250.0), response.getTotalShippingCosts());
        assertEquals(2, response.getCostBySpeed().size());

        assertEquals(DeliverySpeed.STANDARD, response.getCostBySpeed().get(0).getSpeed());
        assertEquals(5L, response.getCostBySpeed().get(0).getOrderCount());
        assertEquals(BigDecimal.valueOf(150.0), response.getCostBySpeed().get(0).getTotalCost());
    }
}
