package com.example.shipping.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ShippingChargeResponseDTO(
        BigDecimal shippingCharge) {
}
