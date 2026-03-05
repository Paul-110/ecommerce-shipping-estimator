package com.example.shipping.shipping;

import com.example.shipping.common.warehouse.WarehouseService;
import com.example.shipping.shipping.pricing.PricingService;
import com.example.shipping.shipping.pricing.WeightCalculatorService;
import com.example.shipping.shipping.delivery.DeliveryEstimatorService;
import com.example.shipping.common.config.CacheConfig;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.common.entity.Customer;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.common.entity.Product;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.repository.CustomerRepository;
import com.example.shipping.common.repository.ProductRepository;
import com.example.shipping.common.repository.SellerRepository;
import com.example.shipping.common.repository.WarehouseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = ShippingService.class)
@EnableCaching
@Import(CacheConfig.class)
@TestPropertySource(properties = {
                "pricing.base-charge=10.0",
                "pricing.gst-rate=0.18",
                "pricing.express-rate-per-kg=1.2",
                "pricing.fuel-surcharge-multiplier=1.05"
})
class ShippingServiceCachingTest {

        @Autowired
        private ShippingService shippingService;

        @Autowired
        private CacheManager cacheManager;

        @MockBean
        private SellerRepository sellerRepository;

        @MockBean
        private CustomerRepository customerRepository;

        @MockBean
        private ProductRepository productRepository;

        @MockBean
        private WarehouseRepository warehouseRepository;

        @MockBean
        private WarehouseService warehouseService;

        @MockBean
        private PricingService pricingService;

        @MockBean
        private WeightCalculatorService weightCalculatorService;

        @MockBean
        private DeliveryEstimatorService deliveryEstimatorService;

        @Test
        void calculateShipping_WithSameParameters_ShouldUseCache() {
                Long sellerId = 1L;
                Long customerId = 2L;
                DeliverySpeed speed = DeliverySpeed.STANDARD;

                Seller seller = Seller.builder().id(sellerId).name("Test Seller").latitude(10.0).longitude(20.0)
                                .build();
                Customer customer = Customer.builder().id(customerId).name("Test Customer").latitude(11.0)
                                .longitude(21.0).build();
                Warehouse warehouse = Warehouse.builder().id(5L).name("Test Warehouse").latitude(10.5).longitude(20.5)
                                .build();

                Product p1 = Product.builder().price(BigDecimal.valueOf(100.0)).weightInKg(10.0).build();

                when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
                when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
                when(warehouseService.findNearestWarehouse(seller.getLatitude(), seller.getLongitude()))
                                .thenReturn(warehouse);
                when(productRepository.findBySellerId(sellerId)).thenReturn(List.of(p1));

                when(weightCalculatorService.calculateBillableWeight(any())).thenReturn(10.0);

                PricingBreakdown mockPricing = new PricingBreakdown(
                                new BigDecimal("100.0"), 10.0, 10.0, 10.0,
                                new BigDecimal("10.00"), new BigDecimal("500.00"), new BigDecimal("25.00"),
                                BigDecimal.ZERO, new BigDecimal("96.30"), new BigDecimal("631.30"), false);

                when(pricingService.computePrice(anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                                any(BigDecimal.class), any(DeliverySpeed.class), any(TransportStrategy.class)))
                                .thenReturn(mockPricing);

                CombinedShippingResponseDTO firstCallResponse = shippingService.calculateShipping(sellerId, customerId,
                                speed);
                assertNotNull(firstCallResponse);

                CombinedShippingResponseDTO secondCallResponse = shippingService.calculateShipping(sellerId, customerId,
                                speed);
                assertNotNull(secondCallResponse);

                verify(sellerRepository, times(1)).findById(sellerId);
                verify(pricingService, times(1)).computePrice(anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                                any(BigDecimal.class), any(DeliverySpeed.class), any(TransportStrategy.class));

                assertNotNull(cacheManager.getCache("shippingCache"), "shippingCache should exist");
                assertNotNull(cacheManager.getCache("shippingCache").get("1-2-STANDARD"),
                                "Cache should contain the cached response for 1-2-STANDARD");
        }
}
