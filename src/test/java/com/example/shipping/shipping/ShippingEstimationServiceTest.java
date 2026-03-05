package com.example.shipping.shipping;

import com.example.shipping.common.entity.Product;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.exception.SellerNotFoundException;
import com.example.shipping.common.repository.ProductRepository;
import com.example.shipping.common.repository.SellerRepository;
import com.example.shipping.common.warehouse.WarehouseService;
import com.example.shipping.shipping.delivery.DeliveryEstimatorService;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.shipping.dto.EstimateItemDTO;
import com.example.shipping.shipping.dto.EstimateRequestDTO;
import com.example.shipping.shipping.dto.EstimateResponseDTO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShippingEstimationServiceTest {

        @Mock
        private SellerRepository sellerRepository;
        @Mock
        private ProductRepository productRepository;
        @Mock
        private WarehouseService warehouseService;
        @Mock
        private PricingService pricingService;
        @Mock
        private WeightCalculatorService weightCalculatorService;
        @Mock
        private DeliveryEstimatorService deliveryEstimatorService;
        @Mock
        private TransportStrategy transportStrategy;

        @InjectMocks
        private ShippingEstimationService shippingEstimationService;

        private Seller seller;
        private Warehouse warehouse;
        private Product product1;
        private Product product2;

        @BeforeEach
        void setUp() {
                seller = new Seller();
                seller.setId(1L);
                seller.setName("Test Seller");

                warehouse = new Warehouse();
                warehouse.setId(5L);
                warehouse.setLatitude(12.0);
                warehouse.setLongitude(77.0);

                product1 = new Product();
                product1.setId(10L);
                product1.setWeightInKg(1.5);
                product1.setPrice(BigDecimal.valueOf(100));
                product2 = new Product();
                product2.setId(15L);
                product2.setWeightInKg(2.0);
                product2.setPrice(BigDecimal.valueOf(200));
        }

        @Test
        void testEstimateShipping_Success() {
                EstimateRequestDTO request = EstimateRequestDTO.builder()
                                .sellerId(1L)
                                .customerLat(12.97)
                                .customerLng(77.59)
                                .items(List.of(
                                                new EstimateItemDTO(10L, 2),
                                                new EstimateItemDTO(15L, 1)))
                                .deliverySpeed(DeliverySpeed.EXPRESS)
                                .build();

                when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
                when(warehouseService.findNearestWarehouse(12.97, 77.59)).thenReturn(warehouse);
                when(productRepository.findById(10L)).thenReturn(Optional.of(product1));
                when(productRepository.findById(15L)).thenReturn(Optional.of(product2));

                when(weightCalculatorService.calculateTotalActualWeight(anyList())).thenReturn(4.0);
                when(weightCalculatorService.calculateTotalVolumetricWeight(anyList())).thenReturn(5.0);
                when(weightCalculatorService.calculateBillableWeight(anyList())).thenReturn(5.0);

                PricingBreakdown breakdown = new PricingBreakdown(
                                BigDecimal.ZERO, 4.0, 5.0, 5.0,
                                BigDecimal.valueOf(100), BigDecimal.ZERO, BigDecimal.ZERO,
                                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.valueOf(100), false);

                when(pricingService.computePrice(anyDouble(), eq(4.0), eq(5.0), eq(5.0), any(BigDecimal.class),
                                eq(DeliverySpeed.EXPRESS), any(TransportStrategy.class)))
                                .thenReturn(breakdown);

                when(deliveryEstimatorService.estimateDeliveryDays(any(TransportStrategy.class))).thenReturn(2);

                EstimateResponseDTO response = shippingEstimationService.estimateShipping(request);

                assertNotNull(response);
                assertEquals(BigDecimal.valueOf(100), response.getEstimatedShippingCharge());
                assertEquals(2, response.getEstimatedDeliveryDays());
                assertEquals(5L, response.getNearestWarehouseId());
                assertTrue(response.getDistanceKm() > 0);

                verify(sellerRepository).findById(1L);
                verify(warehouseService).findNearestWarehouse(12.97, 77.59);
                verify(productRepository).findById(10L);
                verify(productRepository).findById(15L);
        }

        @Test
        void testEstimateShipping_SellerNotFound() {
                EstimateRequestDTO request = EstimateRequestDTO.builder()
                                .sellerId(99L)
                                .customerLat(12.97)
                                .customerLng(77.59)
                                .items(List.of())
                                .deliverySpeed(DeliverySpeed.STANDARD)
                                .build();

                when(sellerRepository.findById(99L)).thenReturn(Optional.empty());

                assertThrows(SellerNotFoundException.class, () -> shippingEstimationService.estimateShipping(request));
        }
}
