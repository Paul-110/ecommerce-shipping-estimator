package com.example.shipping.distance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistanceComparisonResponseDTO {
    private double lat1;
    private double lon1;
    private double lat2;
    private double lon2;
    private List<DistanceComparisonItemDTO> comparisons;
}
