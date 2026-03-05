package com.example.shipping.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record WarehouseLocationDTO(
        double lat,
        @JsonProperty("long") double longitude) {
}
