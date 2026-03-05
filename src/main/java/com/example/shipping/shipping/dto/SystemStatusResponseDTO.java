package com.example.shipping.shipping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatusResponseDTO {
    private String uptime;
    private long totalOrdersProcessed;
    private double averageShippingCharge;
    private Map<String, String> externalDependencyHealth;
}
