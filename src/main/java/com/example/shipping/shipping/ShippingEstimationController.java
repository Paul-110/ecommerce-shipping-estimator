package com.example.shipping.shipping;

import com.example.shipping.shipping.dto.EstimateRequestDTO;
import com.example.shipping.shipping.dto.EstimateResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping Estimation", description = "Pure functional shipping estimation for pre-order scenarios")
public class ShippingEstimationController {

    private final ShippingEstimationService shippingEstimationService;

    @Operation(summary = "Calculate shipping estimation for items (Pre-Order)", description = "Functional endpoint that estimates shipping without creating a persistent order.")
    public ResponseEntity<EstimateResponseDTO> getShippingEstimate(
            @Valid @RequestBody EstimateRequestDTO request) {
        log.info("Received request for pure functional shipping estimation: {}", request);
        EstimateResponseDTO responseDTO = shippingEstimationService.estimateShipping(request);
        log.info("Estimation computation completed successfully.");
        return ResponseEntity.ok(responseDTO);
    }
}
