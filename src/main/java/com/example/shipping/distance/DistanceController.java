package com.example.shipping.distance;

import com.example.shipping.distance.dto.DistanceComparisonResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/distance")
@RequiredArgsConstructor
@Tag(name = "Distance Metrics", description = "Comparison of distance calculation strategies")
public class DistanceController {

    private final DistanceComparisonService distanceComparisonService;

    @Operation(summary = "Compare Haversine vs Google Distance Matrix", description = "Returns distance between two coordinates using both mathematical Haversine formula and external Google API (simulated).")
    @ApiResponse(responseCode = "200", description = "Successfully compared distances")
    @GetMapping("/compare")
    public ResponseEntity<DistanceComparisonResponseDTO> compareDistances(
            @RequestParam double lat1,
            @RequestParam double lon1,
            @RequestParam double lat2,
            @RequestParam double lon2) {

        log.info("Received distance comparison request: [{}, {}] to [{}, {}]", lat1, lon1, lat2, lon2);
        DistanceComparisonResponseDTO response = distanceComparisonService.compareDistances(lat1, lon1, lat2, lon2);
        return ResponseEntity.ok(response);
    }
}
