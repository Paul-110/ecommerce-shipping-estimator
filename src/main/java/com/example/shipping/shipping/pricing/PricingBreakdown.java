package com.example.shipping.shipping.pricing;

import java.math.BigDecimal;

public record PricingBreakdown(
                BigDecimal orderValue,
                double totalActualWeight,
                double totalVolumetricWeight,
                double billableWeight,
                BigDecimal baseCharge,
                BigDecimal transportCharge,
                BigDecimal fuelSurchargeAmount,
                BigDecimal expressCharge,
                BigDecimal gst,
                BigDecimal totalCharge,
                boolean freeShippingApplied) {
}
