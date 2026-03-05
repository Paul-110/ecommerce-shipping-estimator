package com.example.shipping.shipping;

import com.example.shipping.shipping.dto.SystemStatusResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/shipping/system")
@RequiredArgsConstructor
@Tag(name = "System Metrics", description = "High-level overview of system usage and health")
public class SystemStatusController {

    private final SystemStatusService systemStatusService;

    @Operation(summary = "Get system status and metrics", description = "Returns total orders processed, average shipping charges, and system uptime.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved system status")
    @GetMapping("/status")
    public ResponseEntity<SystemStatusResponseDTO> getSystemStatus() {
        log.info("Received request for system status");
        SystemStatusResponseDTO status = systemStatusService.getSystemStatus();
        log.info("Returning system status: {} orders processed", status.getTotalOrdersProcessed());
        return ResponseEntity.ok(status);
    }
}
