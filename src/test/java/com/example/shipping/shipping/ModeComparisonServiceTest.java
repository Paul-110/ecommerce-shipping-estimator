package com.example.shipping.shipping;

import com.example.shipping.common.entity.Customer;
import com.example.shipping.common.entity.Product;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.order.OrderRepository;
import com.example.shipping.order.Order;
import com.example.shipping.order.OrderItem;
import com.example.shipping.shipping.delivery.DeliveryEstimatorService;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.shipping.dto.ModeComparisonResponseDTO;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.shipping.pricing.PricingService;
import com.example.shipping.shipping.pricing.WeightCalculatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModeComparisonServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private PricingService pricingService;
    @Mock
    private WeightCalculatorService weightCalculatorService;
    @Mock
    private DeliveryEstimatorService deliveryEstimatorService;

    @InjectMocks
    private ModeComparisonService modeComparisonService;

    private Order order;

    @BeforeEach
    void setUp() {
        Seller seller = new Seller();
        seller.setId(1L);
        seller.setLatitude(10.0);
        seller.setLongitude(20.0);

        Customer customer = new Customer();
        customer.setId(2L);
        customer.setLatitude(11.0);
        customer.setLongitude(21.0);

        Product p = new Product();
        p.setPrice(BigDecimal.valueOf(100.0));

        OrderItem item = new OrderItem();
        item.setProduct(p);
        item.setQuantity(2);

        order = new Order();
        order.setId(100L);
        order.setSeller(seller);
        order.setCustomer(customer);
        order.setItems(List.of(item));
        order.setDeliverySpeed(DeliverySpeed.STANDARD);
    }

    @Test
    void testCompareModesForOrder() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        when(weightCalculatorService.calculateTotalActualWeight(any())).thenReturn(2.0);
        when(weightCalculatorService.calculateTotalVolumetricWeight(any())).thenReturn(3.0);
        when(weightCalculatorService.calculateBillableWeight(any())).thenReturn(3.0);

        PricingBreakdown breakdown = new PricingBreakdown(
                BigDecimal.valueOf(200.0), 2.0, 3.0, 3.0,
                BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.valueOf(20), false);

        when(pricingService.computePrice(
                anyDouble(), eq(2.0), eq(3.0), eq(3.0), eq(BigDecimal.valueOf(200.0)),
                eq(DeliverySpeed.STANDARD), any(TransportStrategy.class))).thenReturn(breakdown);

        when(deliveryEstimatorService.estimateDeliveryDays(any(TransportStrategy.class))).thenReturn(3);

        ModeComparisonResponseDTO response = modeComparisonService.compareModesForOrder(100L);

        assertNotNull(response);
        assertEquals(100L, response.getOrderId());
        assertEquals(3, response.getComparisons().size());
        assertEquals("MINI_VAN", response.getComparisons().get(0).getTransportMode());
        assertEquals(BigDecimal.valueOf(20), response.getComparisons().get(0).getEstimatedCost());
        assertEquals(3, response.getComparisons().get(0).getEstimatedDays());
    }
}
