package com.example.shipping.order;

import com.example.shipping.shipping.delivery.DeliverySpeed;

import java.math.BigDecimal;

public interface ShippingCostProjection {
    DeliverySpeed getSpeed();

    Long getOrderCount();

    BigDecimal getTotalCost();
}
