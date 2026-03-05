package com.example.shipping.shipping;

import com.example.shipping.order.OrderRepository;
import com.example.shipping.shipping.dto.SystemStatusResponseDTO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemStatusService {

    private final OrderRepository orderRepository;
    private long startTime;

    @PostConstruct
    public void init() {
        this.startTime = System.currentTimeMillis();
    }

    public SystemStatusResponseDTO getSystemStatus() {
        log.info("Fetching system health and metrics");

        long uptimeMillis = System.currentTimeMillis() - startTime;
        long hours = TimeUnit.MILLISECONDS.toHours(uptimeMillis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(uptimeMillis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(uptimeMillis) % 60;
        String uptime = String.format("%02d:%02d:%02d", hours, minutes, seconds);

        long totalOrders = orderRepository.count();
        Double avgChargeOpt = orderRepository.getAverageShippingCharge();
        double avgCharge = avgChargeOpt != null ? avgChargeOpt : 0.0;

        Map<String, String> externalHealth = new HashMap<>();
        externalHealth.put("PaymentGateway", "UP");
        externalHealth.put("MapService", "SLOW");
        externalHealth.put("InventorySystem", "UP");

        return SystemStatusResponseDTO.builder()
                .uptime(uptime)
                .totalOrdersProcessed(totalOrders)
                .averageShippingCharge(Math.round(avgCharge * 100.0) / 100.0)
                .externalDependencyHealth(externalHealth)
                .build();
    }
}
