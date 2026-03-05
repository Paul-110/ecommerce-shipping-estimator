package com.example.shipping.shipping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SellerAnalyticsDTO {
    private Long sellerId;
    private long totalOrders;
    private BigDecimal totalShippingCosts;
    private List<ShippingCostBySpeedDTO> costBySpeed;
}
