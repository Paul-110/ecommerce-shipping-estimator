package com.example.shipping.distance;

import com.example.shipping.distance.dto.DistanceComparisonItemDTO;
import com.example.shipping.distance.dto.DistanceComparisonResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DistanceComparisonService {

    private final List<DistanceStrategy> strategies;

    public DistanceComparisonResponseDTO compareDistances(double lat1, double lon1, double lat2, double lon2) {
        log.info("Comparing distances between [{}, {}] and [{}, {}] using {} strategies",
                lat1, lon1, lat2, lon2, strategies.size());

        List<DistanceComparisonItemDTO> comparisons = strategies.stream()
                .map(strategy -> DistanceComparisonItemDTO.builder()
                        .strategyName(strategy.getStrategyName())
                        .distanceKm(strategy.calculateDistance(lat1, lon1, lat2, lon2))
                        .build())
                .collect(Collectors.toList());

        return DistanceComparisonResponseDTO.builder()
                .lat1(lat1)
                .lon1(lon1)
                .lat2(lat2)
                .lon2(lon2)
                .comparisons(comparisons)
                .build();
    }
}
