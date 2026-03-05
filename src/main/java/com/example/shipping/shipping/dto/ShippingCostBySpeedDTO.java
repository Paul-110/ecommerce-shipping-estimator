package com.example.shipping.shipping.dto;

import com.example.shipping.shipping.delivery.DeliverySpeed;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingCostBySpeedDTO {
    private DeliverySpeed speed;
    private long orderCount;
    private BigDecimal totalCost;
}
