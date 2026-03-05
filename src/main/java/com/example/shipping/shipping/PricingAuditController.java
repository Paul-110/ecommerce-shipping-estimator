package com.example.shipping.shipping;

import com.example.shipping.shipping.pricing.PricingBreakdown;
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
@Tag(name = "Pricing Audit", description = "Detailed breakdown of shipping cost calculations")
public class PricingAuditController {

    private final PricingAuditService pricingAuditService;

    @Operation(summary = "Audit shipping price for an existing order", description = "Returns a complete breakdown of how the final shipping charge was calculated.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved pricing audit breakdown")
    @ApiResponse(responseCode = "404", description = "Order not found")
    @GetMapping("/{orderId}/audit")
    public ResponseEntity<PricingBreakdown> auditPricing(@PathVariable Long orderId) {
        log.info("Received request for pricing audit on Order ID: {}", orderId);
        PricingBreakdown breakdown = pricingAuditService.auditPricingForOrder(orderId);
        log.info("Pricing audit returned successfully for Order ID: {}", orderId);
        return ResponseEntity.ok(breakdown);
    }
}
