package com.example.shipping.shipping;

import com.example.shipping.common.dto.NearestWarehouseResponseDTO;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CombinedShippingResponseDTO(
                BigDecimal shippingCharge,
                NearestWarehouseResponseDTO nearestWarehouse) {
}
