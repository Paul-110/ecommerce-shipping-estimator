package com.example.shipping.common.dto;

import lombok.Builder;

@Builder
public record NearestWarehouseResponseDTO(
        Long warehouseId,
        WarehouseLocationDTO warehouseLocation) {
}
