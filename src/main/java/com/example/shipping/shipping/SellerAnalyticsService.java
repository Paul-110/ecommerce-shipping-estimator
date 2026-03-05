package com.example.shipping.shipping;

import com.example.shipping.order.OrderRepository;
import com.example.shipping.order.ShippingCostProjection;
import com.example.shipping.shipping.dto.SellerAnalyticsDTO;
import com.example.shipping.shipping.dto.ShippingCostBySpeedDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SellerAnalyticsService {

    private final OrderRepository orderRepository;

    public SellerAnalyticsDTO getSellerAnalytics(Long sellerId) {
        log.info("Fetching shipping analytics for Seller ID: {}", sellerId);
        List<ShippingCostProjection> projections = orderRepository.findShippingCostsBySellerId(sellerId);

        long totalOrders = 0;
        BigDecimal totalCosts = BigDecimal.ZERO;
        List<ShippingCostBySpeedDTO> costBySpeedList = new ArrayList<>();

        for (ShippingCostProjection proj : projections) {
            long count = proj.getOrderCount() != null ? proj.getOrderCount() : 0;
            BigDecimal cost = proj.getTotalCost() != null ? proj.getTotalCost() : BigDecimal.ZERO;

            totalOrders += count;
            totalCosts = totalCosts.add(cost);

            costBySpeedList.add(ShippingCostBySpeedDTO.builder()
                    .speed(proj.getSpeed())
                    .orderCount(count)
                    .totalCost(cost)
                    .build());
        }

        return SellerAnalyticsDTO.builder()
                .sellerId(sellerId)
                .totalOrders(totalOrders)
                .totalShippingCosts(totalCosts)
                .costBySpeed(costBySpeedList)
                .build();
    }
}
