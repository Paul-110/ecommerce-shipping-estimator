package com.example.shipping.shipping.pricing;

import com.example.shipping.shipping.pricing.PricingProperties;
import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.shipping.TransportStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class PricingServiceTest {

    @InjectMocks
    private PricingService pricingService;

    @Mock
    private TransportStrategy mockStrategy;

    @Mock
    private PricingProperties mockPricingProperties;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        when(mockPricingProperties.getBaseCharge()).thenReturn(new BigDecimal("10.00"));
        when(mockPricingProperties.getExpressRatePerKg()).thenReturn(new BigDecimal("1.20"));
        when(mockPricingProperties.getGstRate()).thenReturn(new BigDecimal("0.18"));
        when(mockPricingProperties.getFuelSurchargeMultiplier()).thenReturn(new BigDecimal("1.05"));
        when(mockPricingProperties.getFreeShippingThreshold()).thenReturn(new BigDecimal("5000.00"));
        when(mockPricingProperties.getMinimumTransportCharge()).thenReturn(new BigDecimal("50.00"));
    }

    @Test
    void computePrice_StandardSpeed_ShouldApplyFuelSurchargeAndGst() {
        double distance = 100.0;
        double actualWeight = 5.0;
        double volumetricWeight = 4.0;
        double billableWeight = 5.0; // max
        BigDecimal orderValue = new BigDecimal("1000.00");
        double mockedTransportCharge = 100.0; // 100 before fuel
        DeliverySpeed speed = DeliverySpeed.STANDARD;

        when(mockStrategy.calculateCharge(distance, billableWeight)).thenReturn(mockedTransportCharge);

        PricingBreakdown result = pricingService.computePrice(distance, actualWeight, volumetricWeight, billableWeight,
                orderValue, speed, mockStrategy);

        // Assert Transport with Fuel -> 100 * 1.05 = 105.00
        assertEquals(new BigDecimal("105.00"), result.transportCharge());

        // Assert Base -> 10.00
        assertEquals(new BigDecimal("10.00"), result.baseCharge());

        // Assert Express -> 0.00
        assertEquals(new BigDecimal("0.00"), result.expressCharge());

        // Assert GST -> (105 + 10) * 0.18 = 20.70
        assertEquals(new BigDecimal("20.70"), result.gst());

        // Total -> 115.00 + 20.70 = 135.70
        assertEquals(new BigDecimal("135.70"), result.totalCharge());
    }

    @Test
    void computePrice_ExpressSpeed_ShouldIncludeExpressSurcharge() {
        double distance = 100.0;
        double billableWeight = 5.0;
        BigDecimal orderValue = new BigDecimal("1000.00");
        double mockedTransportCharge = 100.0;
        DeliverySpeed speed = DeliverySpeed.EXPRESS;

        when(mockStrategy.calculateCharge(distance, billableWeight)).thenReturn(mockedTransportCharge);

        PricingBreakdown result = pricingService.computePrice(distance, billableWeight, billableWeight, billableWeight,
                orderValue, speed, mockStrategy);

        // Express charge = 1.20 * 5.0 = 6.00
        assertEquals(new BigDecimal("6.00"), result.expressCharge());
    }

    @Test
    void computePrice_BelowMinimumFloor_ShouldEnforceMinimumTransportCharge() {
        double distance = 10.0;
        double billableWeight = 1.0;
        BigDecimal orderValue = new BigDecimal("500.00");
        double mockedTransportCharge = 10.0; // Small transport charge
        DeliverySpeed speed = DeliverySpeed.STANDARD;

        when(mockStrategy.calculateCharge(distance, billableWeight)).thenReturn(mockedTransportCharge);

        PricingBreakdown result = pricingService.computePrice(distance, billableWeight, billableWeight, billableWeight,
                orderValue, speed, mockStrategy);

        // Minimum floor is 50.00, fuel on 10 is 10.50, so uses 50.00
        assertEquals(new BigDecimal("50.00"), result.transportCharge());
    }

    @Test
    void computePrice_ExceedsFreeShippingThreshold_ShouldApplyFreeShipping() {
        double distance = 500.0;
        double billableWeight = 10.0;
        BigDecimal orderValue = new BigDecimal("6000.00"); // Above 5000
        double mockedTransportCharge = 200.0;
        DeliverySpeed speed = DeliverySpeed.STANDARD;

        when(mockStrategy.calculateCharge(distance, billableWeight)).thenReturn(mockedTransportCharge);

        PricingBreakdown result = pricingService.computePrice(distance, billableWeight, billableWeight, billableWeight,
                orderValue, speed, mockStrategy);

        // Transport charge should be forced to 0
        assertEquals(new BigDecimal("0.00"), result.transportCharge());
        assertTrue(result.freeShippingApplied());

        // Express charge is 0
        // Base is 10.00
        // GST -> 10 * 0.18 = 1.80
        // Total -> 11.80
        assertEquals(new BigDecimal("11.80"), result.totalCharge());
    }
}
