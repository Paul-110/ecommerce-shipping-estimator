package com.example.shipping.shipping;

import com.example.shipping.common.entity.Customer;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.order.OrderRepository;
import com.example.shipping.distance.DistanceUtil;
import com.example.shipping.order.Order;
import com.example.shipping.order.OrderItem;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.shipping.pricing.PricingService;
import com.example.shipping.shipping.pricing.WeightCalculatorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PricingAuditService {

        private final OrderRepository orderRepository;
        private final PricingService pricingService;
        private final WeightCalculatorService weightCalculatorService;

        public PricingBreakdown auditPricingForOrder(Long orderId) {
                log.info("Performing pricing audit for Order ID: {}", orderId);

                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));

                Seller seller = order.getSeller();
                Customer customer = order.getCustomer();

                double distanceKm = DistanceUtil.calculateDistanceInKm(
                                seller.getLatitude(), seller.getLongitude(),
                                customer.getLatitude(), customer.getLongitude());

                List<OrderItem> items = order.getItems();
                double actualWeight = weightCalculatorService.calculateTotalActualWeight(items);
                double volumetricWeight = weightCalculatorService.calculateTotalVolumetricWeight(items);
                double billableWeight = weightCalculatorService.calculateBillableWeight(items);

                BigDecimal orderValue = items.stream()
                                .map(item -> item.getProduct().getPrice()
                                                .multiply(BigDecimal.valueOf(item.getQuantity())))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                TransportStrategy strategy = TransportStrategyFactory.getStrategy(distanceKm);

                PricingBreakdown breakdown = pricingService.computePrice(
                                distanceKm, actualWeight, volumetricWeight, billableWeight,
                                orderValue, order.getDeliverySpeed(), strategy);

                log.info("Pricing audit completed for Order ID: {}", orderId);
                return breakdown;
        }
}
