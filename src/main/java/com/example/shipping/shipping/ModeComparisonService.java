package com.example.shipping.shipping;

import com.example.shipping.common.entity.Customer;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.order.OrderRepository;
import com.example.shipping.distance.DistanceUtil;
import com.example.shipping.order.Order;
import com.example.shipping.order.OrderItem;
import com.example.shipping.shipping.delivery.DeliveryEstimatorService;
import com.example.shipping.shipping.dto.ModeComparisonItemDTO;
import com.example.shipping.shipping.dto.ModeComparisonResponseDTO;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.shipping.pricing.PricingService;
import com.example.shipping.shipping.pricing.WeightCalculatorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModeComparisonService {

        private final OrderRepository orderRepository;
        private final PricingService pricingService;
        private final WeightCalculatorService weightCalculatorService;
        private final DeliveryEstimatorService deliveryEstimatorService;

        public ModeComparisonResponseDTO compareModesForOrder(Long orderId) {
                log.info("Comparing transport modes for Order ID: {}", orderId);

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

                List<TransportStrategy> strategies = List.of(
                                new MiniVanStrategy(),
                                new TruckStrategy(),
                                new AeroplaneStrategy());

                List<ModeComparisonItemDTO> comparisons = new ArrayList<>();

                for (TransportStrategy strategy : strategies) {
                        PricingBreakdown bd = pricingService.computePrice(
                                        distanceKm, actualWeight, volumetricWeight, billableWeight,
                                        orderValue, order.getDeliverySpeed(), strategy);

                        int days = deliveryEstimatorService.estimateDeliveryDays(strategy);

                        comparisons.add(ModeComparisonItemDTO.builder()
                                        .transportMode(strategy.getTransportMode())
                                        .estimatedCost(bd.totalCharge())
                                        .estimatedDays(days)
                                        .build());
                }

                return ModeComparisonResponseDTO.builder()
                                .orderId(orderId)
                                .distanceKm(Math.round(distanceKm * 100.0) / 100.0)
                                .comparisons(comparisons)
                                .build();
        }
}
