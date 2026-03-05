package com.example.shipping.shipping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstimateResponseDTO {
    private BigDecimal estimatedShippingCharge;
    private int estimatedDeliveryDays;
    private Long nearestWarehouseId;
    private double distanceKm;
}
