package com.example.shipping.shipping;

import com.example.shipping.common.warehouse.WarehouseService;
import com.example.shipping.shipping.pricing.PricingService;
import com.example.shipping.shipping.pricing.WeightCalculatorService;
import com.example.shipping.shipping.delivery.DeliveryEstimatorService;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.common.entity.Customer;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.common.entity.Product;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.exception.InvalidWeightException;
import com.example.shipping.common.exception.SellerNotFoundException;
import com.example.shipping.common.repository.CustomerRepository;
import com.example.shipping.common.repository.ProductRepository;
import com.example.shipping.common.repository.SellerRepository;
import com.example.shipping.common.repository.WarehouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShippingServiceTest {

        @InjectMocks
        private ShippingService shippingService;

        @Mock
        private SellerRepository sellerRepository;

        @Mock
        private CustomerRepository customerRepository;

        @Mock
        private ProductRepository productRepository;

        @Mock
        private WarehouseRepository warehouseRepository;

        @Mock
        private WarehouseService warehouseService;

        @Mock
        private PricingService pricingService;

        @Mock
        private WeightCalculatorService weightCalculatorService;

        @Mock
        private DeliveryEstimatorService deliveryEstimatorService;

        @BeforeEach
        void setUp() {
                MockitoAnnotations.openMocks(this);
        }

        @Test
        void calculateShipping_ValidInputs_ShouldReturnCompleteShippingResponseDTO() {
                // Arrange
                Long sellerId = 1L;
                Long customerId = 2L;
                DeliverySpeed speed = DeliverySpeed.STANDARD;

                Seller seller = Seller.builder().id(sellerId).name("Test Seller").latitude(10.0).longitude(20.0)
                                .build();
                Customer customer = Customer.builder().id(customerId).name("Test Customer").latitude(11.0)
                                .longitude(21.0)
                                .build();
                Warehouse warehouse = Warehouse.builder().id(5L).name("Test Warehouse").latitude(10.5).longitude(20.5)
                                .build();

                // Product
                Product p1 = Product.builder().price(BigDecimal.valueOf(100.0)).weightInKg(10.0).build();

                when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
                when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
                when(warehouseService.findNearestWarehouse(seller.getLatitude(), seller.getLongitude()))
                                .thenReturn(warehouse);
                when(productRepository.findBySellerId(sellerId)).thenReturn(List.of(p1));

                when(weightCalculatorService.calculateTotalActualWeight(any())).thenReturn(10.0);
                when(weightCalculatorService.calculateTotalVolumetricWeight(any())).thenReturn(12.0);
                when(weightCalculatorService.calculateBillableWeight(any())).thenReturn(12.0);
                when(deliveryEstimatorService.estimateDeliveryDays(any())).thenReturn(3);

                PricingBreakdown mockPricing = new PricingBreakdown(
                                new BigDecimal("100.0"), 10.0, 12.0, 12.0,
                                new BigDecimal("10.00"), new BigDecimal("500.00"), new BigDecimal("25.00"),
                                BigDecimal.ZERO, new BigDecimal("96.30"), new BigDecimal("631.30"), false);

                when(pricingService.computePrice(anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                                any(BigDecimal.class),
                                any(DeliverySpeed.class), any(TransportStrategy.class)))
                                .thenReturn(mockPricing);

                // Act
                CombinedShippingResponseDTO result = shippingService.calculateShipping(sellerId, customerId, speed);

                // Assert
                assertNotNull(result, "Shipping response should not be null");
                assertEquals(warehouse.getId(), result.nearestWarehouse().warehouseId(),
                                "Warehouse ID should match the nearest warehouse");
                assertEquals(mockPricing.totalCharge(), result.shippingCharge(), "Total charge should match breakdown");

                // Verify interactions
                verify(sellerRepository, times(1)).findById(sellerId);
                verify(customerRepository, times(1)).findById(customerId);
                verify(warehouseService, times(1)).findNearestWarehouse(seller.getLatitude(), seller.getLongitude());
                verify(pricingService, times(1)).computePrice(anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                                any(BigDecimal.class), any(DeliverySpeed.class),
                                any(TransportStrategy.class));
        }

        @Test
        void calculateShipping_SellerNotFound_ShouldThrowSellerNotFoundException() {
                Long invalidSellerId = 999L;
                Long customerId = 2L;
                DeliverySpeed speed = DeliverySpeed.STANDARD;

                when(sellerRepository.findById(invalidSellerId)).thenReturn(Optional.empty());

                SellerNotFoundException exception = assertThrows(SellerNotFoundException.class,
                                () -> shippingService.calculateShipping(invalidSellerId, customerId, speed));

                assertEquals("Seller not found with ID: " + invalidSellerId, exception.getMessage());
        }

        @Test
        void calculateShipping_NoProducts_ShouldThrowInvalidWeightException() {
                Long sellerId = 1L;
                Long customerId = 2L;
                DeliverySpeed speed = DeliverySpeed.STANDARD;

                Seller seller = Seller.builder().id(sellerId).name("Test Seller").latitude(10.0).longitude(20.0)
                                .build();
                Customer customer = Customer.builder().id(customerId).name("Test Customer").latitude(11.0)
                                .longitude(21.0)
                                .build();
                Warehouse warehouse = Warehouse.builder().id(5L).name("Test Warehouse").latitude(10.5).longitude(20.5)
                                .build();

                when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
                when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
                when(warehouseService.findNearestWarehouse(seller.getLatitude(), seller.getLongitude()))
                                .thenReturn(warehouse);
                when(productRepository.findBySellerId(sellerId)).thenReturn(List.of());

                InvalidWeightException exception = assertThrows(InvalidWeightException.class,
                                () -> shippingService.calculateShipping(sellerId, customerId, speed));

                assertEquals("Seller with ID 1 has no products in inventory. Cannot calculate shipping.",
                                exception.getMessage());
        }

        @Test
        void calculateShipping_WeightLessThanOrEqualZero_ShouldThrowInvalidWeightException() {
                Long sellerId = 1L;
                Long customerId = 2L;
                DeliverySpeed speed = DeliverySpeed.STANDARD;

                Seller seller = Seller.builder().id(sellerId).name("Test Seller").latitude(10.0).longitude(20.0)
                                .build();
                Customer customer = Customer.builder().id(customerId).name("Test Customer").latitude(11.0)
                                .longitude(21.0)
                                .build();
                Warehouse warehouse = Warehouse.builder().id(5L).name("Test Warehouse").latitude(10.5).longitude(20.5)
                                .build();

                Product p1 = Product.builder().price(BigDecimal.valueOf(100.0)).weightInKg(0.0).build();

                when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
                when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
                when(warehouseService.findNearestWarehouse(seller.getLatitude(), seller.getLongitude()))
                                .thenReturn(warehouse);
                when(productRepository.findBySellerId(sellerId)).thenReturn(List.of(p1));

                when(weightCalculatorService.calculateBillableWeight(any())).thenReturn(0.0);

                InvalidWeightException exception = assertThrows(InvalidWeightException.class,
                                () -> shippingService.calculateShipping(sellerId, customerId, speed));

                assertEquals("Total product weight must be > 0.0 and < 1000.0 kg. Actual: 0.0", exception.getMessage());
        }
}
