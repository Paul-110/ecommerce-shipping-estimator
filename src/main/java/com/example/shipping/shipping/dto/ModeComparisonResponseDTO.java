package com.example.shipping.shipping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModeComparisonResponseDTO {
    private Long orderId;
    private double distanceKm;
    private List<ModeComparisonItemDTO> comparisons;
}
