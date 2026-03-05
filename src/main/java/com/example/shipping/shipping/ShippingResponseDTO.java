package com.example.shipping.shipping;

import java.math.BigDecimal;

public record ShippingResponseDTO(
        Long warehouseId,
        double distanceInKm,
        String transportMode,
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
        int estimatedDeliveryDays,
        boolean freeShippingApplied) {
}
