package com.example.shipping.distance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistanceComparisonItemDTO {
    private String strategyName;
    private double distanceKm;
}
