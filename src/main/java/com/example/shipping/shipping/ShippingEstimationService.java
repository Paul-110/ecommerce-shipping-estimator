package com.example.shipping.shipping;

import com.example.shipping.common.entity.Product;
import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.exception.SellerNotFoundException;
import com.example.shipping.common.repository.ProductRepository;
import com.example.shipping.common.repository.SellerRepository;
import com.example.shipping.common.warehouse.WarehouseService;
import com.example.shipping.distance.DistanceUtil;
import com.example.shipping.order.OrderItem;
import com.example.shipping.shipping.delivery.DeliveryEstimatorService;
import com.example.shipping.shipping.dto.EstimateRequestDTO;
import com.example.shipping.shipping.dto.EstimateResponseDTO;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.shipping.pricing.PricingService;
import com.example.shipping.shipping.pricing.WeightCalculatorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingEstimationService {

        private final SellerRepository sellerRepository;
        private final ProductRepository productRepository;
        private final WarehouseService warehouseService;
        private final PricingService pricingService;
        private final WeightCalculatorService weightCalculatorService;
        private final DeliveryEstimatorService deliveryEstimatorService;

        public EstimateResponseDTO estimateShipping(EstimateRequestDTO request) {
                log.info("Estimating shipping for seller {} to location [{}, {}]",
                                request.getSellerId(), request.getCustomerLat(), request.getCustomerLng());

                Long sellerId = request.getSellerId();

                sellerRepository.findById(sellerId)
                                .orElseThrow(() -> new SellerNotFoundException(
                                                "Seller not found with id: " + sellerId));

                Warehouse nearestWarehouse = warehouseService.findNearestWarehouse(
                                request.getCustomerLat(), request.getCustomerLng());

                double distance = DistanceUtil.calculateDistanceInKm(
                                request.getCustomerLat(), request.getCustomerLng(),
                                nearestWarehouse.getLatitude(), nearestWarehouse.getLongitude());

                List<OrderItem> dummyItems = request.getItems().stream().map(itemDto -> {
                        Long productId = itemDto.getProductId();
                        Product p = productRepository.findById(productId)
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Product not found: " + productId));
                        return OrderItem.builder().product(p).quantity(itemDto.getQuantity()).build();
                }).collect(Collectors.toList());

                double actualWeight = weightCalculatorService.calculateTotalActualWeight(dummyItems);
                double volumetricWeight = weightCalculatorService.calculateTotalVolumetricWeight(dummyItems);
                double billableWeight = weightCalculatorService.calculateBillableWeight(dummyItems);

                BigDecimal orderValue = dummyItems.stream()
                                .map(item -> item.getProduct().getPrice()
                                                .multiply(BigDecimal.valueOf(item.getQuantity())))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                TransportStrategy strategy = TransportStrategyFactory.getStrategy(distance);
                PricingBreakdown pricingBreakdown = pricingService.computePrice(
                                distance, actualWeight, volumetricWeight, billableWeight, orderValue,
                                request.getDeliverySpeed(), strategy);

                int deliveryDays = deliveryEstimatorService.estimateDeliveryDays(strategy);

                return EstimateResponseDTO.builder()
                                .estimatedShippingCharge(pricingBreakdown.totalCharge())
                                .estimatedDeliveryDays(deliveryDays)
                                .nearestWarehouseId(nearestWarehouse.getId())
                                .distanceKm(Math.round(distance * 100.0) / 100.0)
                                .build();
        }
}
