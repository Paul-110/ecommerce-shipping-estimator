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
public class ModeComparisonItemDTO {
    private String transportMode;
    private BigDecimal estimatedCost;
    private int estimatedDays;
}
