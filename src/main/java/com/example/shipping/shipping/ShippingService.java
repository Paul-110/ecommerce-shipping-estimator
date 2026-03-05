package com.example.shipping.shipping;

import com.example.shipping.common.repository.WarehouseRepository;
import com.example.shipping.common.warehouse.WarehouseService;
import com.example.shipping.shipping.delivery.DeliveryEstimatorService;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.shipping.pricing.PricingService;
import com.example.shipping.shipping.pricing.WeightCalculatorService;
import com.example.shipping.common.dto.NearestWarehouseResponseDTO;
import com.example.shipping.common.dto.WarehouseLocationDTO;
import com.example.shipping.common.entity.Customer;
import com.example.shipping.common.entity.Product;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.order.OrderItem;
import com.example.shipping.common.exception.CustomerNotFoundException;
import com.example.shipping.common.exception.InvalidWeightException;
import com.example.shipping.common.exception.SellerNotFoundException;
import com.example.shipping.common.exception.WarehouseNotFoundException;
import com.example.shipping.common.repository.CustomerRepository;
import com.example.shipping.common.repository.ProductRepository;
import com.example.shipping.common.repository.SellerRepository;
import com.example.shipping.distance.DistanceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingService {

        private static final double MIN_WEIGHT_KG = 0.0;
        private static final double MAX_WEIGHT_KG = 1000.0;

        private final SellerRepository sellerRepository;
        private final CustomerRepository customerRepository;
        private final ProductRepository productRepository;
        private final WarehouseRepository warehouseRepository;
        private final WarehouseService warehouseService;
        private final PricingService pricingService;
        private final WeightCalculatorService weightCalculatorService;
        private final DeliveryEstimatorService deliveryEstimatorService;

        @Cacheable(value = "shippingCache", key = "#sellerId + '-' + #customerId + '-' + #speed")
        public CombinedShippingResponseDTO calculateShipping(Long sellerId, Long customerId, DeliverySpeed speed) {
                log.info("Starting shipping calculation for Seller ID: {}, Customer ID: {}, Speed: {}", sellerId,
                                customerId,
                                speed);

                Seller seller = fetchSeller(sellerId);
                Customer customer = fetchCustomer(customerId);

                Warehouse nearestWarehouse = warehouseService.findNearestWarehouse(seller.getLatitude(),
                                seller.getLongitude());

                double distanceKm = calculateDistanceToCustomer(nearestWarehouse, customer);

                List<OrderItem> items = generateDummyOrderItemsFromSeller(sellerId);
                if (items.isEmpty()) {
                        throw new InvalidWeightException("Seller with ID " + sellerId
                                        + " has no products in inventory. Cannot calculate shipping.");
                }
                double actualWeight = weightCalculatorService.calculateTotalActualWeight(items);
                double volumetricWeight = weightCalculatorService.calculateTotalVolumetricWeight(items);
                double billableWeight = weightCalculatorService.calculateBillableWeight(items);

                validateWeight(billableWeight);

                BigDecimal orderValue = calculateOrderValue(items);

                TransportStrategy strategy = TransportStrategyFactory.getStrategy(distanceKm);

                PricingBreakdown pricingBreakdown = pricingService.computePrice(distanceKm, actualWeight,
                                volumetricWeight,
                                billableWeight, orderValue, speed, strategy);

                WarehouseLocationDTO locationDTO = WarehouseLocationDTO.builder()
                                .lat(nearestWarehouse.getLatitude())
                                .longitude(nearestWarehouse.getLongitude())
                                .build();

                NearestWarehouseResponseDTO nearest = NearestWarehouseResponseDTO.builder()
                                .warehouseId(nearestWarehouse.getId())
                                .warehouseLocation(locationDTO)
                                .build();

                return CombinedShippingResponseDTO.builder()
                                .shippingCharge(pricingBreakdown.totalCharge())
                                .nearestWarehouse(nearest)
                                .build();
        }

        public ShippingResponseDTO calculateShippingFromWarehouse(Long warehouseId, Long customerId,
                        DeliverySpeed speed) {
                log.info("Starting shipping calculation from Warehouse ID: {}, Customer ID: {}, Speed: {}", warehouseId,
                                customerId, speed);

                Warehouse warehouse = warehouseRepository.findById(warehouseId)
                                .orElseThrow(() -> new WarehouseNotFoundException(
                                                "Warehouse not found with ID: " + warehouseId));
                Customer customer = fetchCustomer(customerId);

                double distanceKm = calculateDistanceToCustomer(warehouse, customer);

                // Simulating a dummy item for warehouse point-to-point calculation since no
                // products are provided in this flow
                double defaultWeightKg = 1.0;
                double defaultVolumetricWeight = 1.0;
                BigDecimal dummyOrderValue = new BigDecimal("100.00");

                TransportStrategy strategy = TransportStrategyFactory.getStrategy(distanceKm);
                int estimatedDeliveryDays = deliveryEstimatorService.estimateDeliveryDays(strategy);

                PricingBreakdown bd = pricingService.computePrice(distanceKm, defaultWeightKg, defaultVolumetricWeight,
                                defaultWeightKg, dummyOrderValue, speed, strategy);

                return new ShippingResponseDTO(
                                warehouseId,
                                distanceKm,
                                strategy.getTransportMode(),
                                dummyOrderValue,
                                defaultWeightKg,
                                defaultVolumetricWeight,
                                defaultWeightKg,
                                bd.baseCharge(),
                                bd.transportCharge(),
                                bd.fuelSurchargeAmount(),
                                bd.expressCharge(),
                                bd.gst(),
                                bd.totalCharge(),
                                estimatedDeliveryDays,
                                bd.freeShippingApplied());
        }

        private Seller fetchSeller(Long sellerId) {
                return sellerRepository.findById(sellerId)
                                .orElseThrow(() -> new SellerNotFoundException(
                                                "Seller not found with ID: " + sellerId));
        }

        private Customer fetchCustomer(Long customerId) {
                return customerRepository.findById(customerId)
                                .orElseThrow(() -> new CustomerNotFoundException(
                                                "Customer not found with ID: " + customerId));
        }

        private double calculateDistanceToCustomer(Warehouse warehouse, Customer customer) {
                return DistanceUtil.calculateDistanceInKm(
                                warehouse.getLatitude(), warehouse.getLongitude(),
                                customer.getLatitude(), customer.getLongitude());
        }

        private List<OrderItem> generateDummyOrderItemsFromSeller(Long sellerId) {
                List<Product> products = productRepository.findBySellerId(sellerId);

                // Simulating that the customer is buying 1 of every product the seller has
                return products.stream().map(p -> {
                        OrderItem item = new OrderItem();
                        item.setProduct(p);
                        item.setQuantity(1);
                        return item;
                }).collect(Collectors.toList());
        }

        private BigDecimal calculateOrderValue(List<OrderItem> items) {
                return items.stream()
                                .map(item -> item.getProduct().getPrice()
                                                .multiply(BigDecimal.valueOf(item.getQuantity())))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        private void validateWeight(double weight) {
                if (weight <= MIN_WEIGHT_KG || weight >= MAX_WEIGHT_KG) {
                        log.error("Invalid overall billable weight calculated: {} kg.", weight);
                        throw new InvalidWeightException(
                                        String.format("Total product weight must be > %s and < %s kg. Actual: %s",
                                                        MIN_WEIGHT_KG,
                                                        MAX_WEIGHT_KG, weight));
                }
        }
}
