package com.example.shipping.shipping;

import com.example.shipping.shipping.dto.SellerAnalyticsDTO;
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
@Tag(name = "Seller Analytics", description = "Insights into shipping costs and volume for sellers")
public class SellerAnalyticsController {

    private final SellerAnalyticsService sellerAnalyticsService;

    @Operation(summary = "Get shipping analytics for a seller", description = "Aggregates historical shipping costs and counts, broken down by delivery speed.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved seller analytics")
    @ApiResponse(responseCode = "404", description = "Seller not found")
    @GetMapping("/seller/{sellerId}/analytics")
    public ResponseEntity<SellerAnalyticsDTO> getSellerAnalytics(@PathVariable Long sellerId) {
        log.info("Received request for seller analytics on Seller ID: {}", sellerId);
        SellerAnalyticsDTO analyticsDTO = sellerAnalyticsService.getSellerAnalytics(sellerId);
        log.info("Seller analytics returned successfully for Seller ID: {}", sellerId);
        return ResponseEntity.ok(analyticsDTO);
    }
}
