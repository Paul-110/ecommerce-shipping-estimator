package com.example.shipping.shipping.pricing;

import com.example.shipping.order.OrderItem;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WeightCalculatorService {

    private static final double VOLUMETRIC_DIVISOR = 5000.0;

    public double calculateTotalActualWeight(List<OrderItem> items) {
        return items.stream()
                .mapToDouble(item -> item.getProduct().getWeightInKg() * item.getQuantity())
                .sum();
    }

    public double calculateTotalVolumetricWeight(List<OrderItem> items) {
        return items.stream()
                .mapToDouble(item -> {
                    double length = item.getProduct().getLengthCm();
                    double width = item.getProduct().getWidthCm();
                    double height = item.getProduct().getHeightCm();
                    return (length * width * height * item.getQuantity()) / VOLUMETRIC_DIVISOR;
                })
                .sum();
    }

    public double calculateBillableWeight(List<OrderItem> items) {
        double actualWeight = calculateTotalActualWeight(items);
        double volumetricWeight = calculateTotalVolumetricWeight(items);
        return Math.max(actualWeight, volumetricWeight);
    }
}
