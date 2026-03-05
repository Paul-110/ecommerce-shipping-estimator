package com.example.shipping.shipping;

import com.example.shipping.shipping.dto.ModeComparisonResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping Analytics", description = "Performance and cost comparison analytics")
public class ShippingComparisonController {

    private final ModeComparisonService modeComparisonService;

    @Operation(summary = "Compare transport modes for an existing order", description = "Calculates costs for all available modes (AIR, SEA, LAND, etc.) and compares them with the selected mode.")
    @ApiResponse(responseCode = "200", description = "Successfully compared transport modes")
    @ApiResponse(responseCode = "404", description = "Order not found")
    @GetMapping("/{orderId}/compare-modes")
    public ResponseEntity<ModeComparisonResponseDTO> compareTransportModes(@PathVariable Long orderId) {
        log.info("Received request to compare transport modes for Order ID: {}", orderId);
        ModeComparisonResponseDTO responseDTO = modeComparisonService.compareModesForOrder(orderId);
        log.info("Finished comparing transport modes for Order ID: {}", orderId);
        return ResponseEntity.ok(responseDTO);
    }
}
