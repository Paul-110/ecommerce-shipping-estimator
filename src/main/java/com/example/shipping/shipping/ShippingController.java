package com.example.shipping.shipping;

import com.example.shipping.shipping.delivery.DeliverySpeed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/shipping-charge")
@RequiredArgsConstructor
@Tag(name = "Shipping Charge", description = "Endpoints for calculating shipping charges for orders")
public class ShippingController {

        private final ShippingService shippingService;

        @Operation(summary = "Calculate shipping charge for a potential order", description = "Computes the shipping cost based on seller and customer locations, taking into account products, weight, dimensions, and delivery speed.")
        @ApiResponse(responseCode = "200", description = "Successfully calculated shipping charge", content = @Content(schema = @Schema(implementation = CombinedShippingResponseDTO.class)))
        @ApiResponse(responseCode = "400", description = "Invalid request parameters or weight violation")
        @ApiResponse(responseCode = "404", description = "Seller or Customer not found")
        @PostMapping("/calculate")
        public ResponseEntity<CombinedShippingResponseDTO> calculateShippingCharge(
                        @Valid @RequestBody ShippingRequestDTO request) {
                log.info("Received request to calculate shipping charge for seller: {}, customer: {}",
                                request.sellerId(),
                                request.customerId());

                CombinedShippingResponseDTO responseDTO = shippingService.calculateShipping(
                                request.sellerId(),
                                request.customerId(),
                                request.deliverySpeed());

                log.info("Shipping charge calculation completed successfully. Result: {}", responseDTO);
                return ResponseEntity.ok(responseDTO);
        }

        @Operation(summary = "Get shipping charge from a specific warehouse", description = "Point-to-point calculation from a warehouse to a customer using a default weight.")
        @ApiResponse(responseCode = "200", description = "Successfully retrieved shipping charge")
        @ApiResponse(responseCode = "404", description = "Warehouse or Customer not found")
        @GetMapping
        public ResponseEntity<ShippingResponseDTO> getShippingCharge(
                        @Parameter(description = "ID of the source warehouse") @RequestParam Long warehouseId,
                        @Parameter(description = "ID of the destination customer") @RequestParam Long customerId,
                        @Parameter(description = "Desired delivery speed") @RequestParam DeliverySpeed deliverySpeed) {

                log.info("Received request to get shipping charge from warehouse: {} to customer: {}", warehouseId,
                                customerId);

                ShippingResponseDTO responseDTO = shippingService.calculateShippingFromWarehouse(
                                warehouseId,
                                customerId,
                                deliverySpeed);

                log.info("Shipping charge retrieval completed successfully. Result: {}", responseDTO);
                return ResponseEntity.ok(responseDTO);
        }
}
