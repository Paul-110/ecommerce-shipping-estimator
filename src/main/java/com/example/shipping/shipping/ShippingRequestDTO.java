package com.example.shipping.shipping;

import com.example.shipping.shipping.delivery.DeliverySpeed;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ShippingRequestDTO(
        @NotNull(message = "Seller ID cannot be null") @Positive(message = "Seller ID must be positive") Long sellerId,

        @NotNull(message = "Customer ID cannot be null") @Positive(message = "Customer ID must be positive") Long customerId,

        @NotNull(message = "Delivery speed cannot be null") DeliverySpeed deliverySpeed) {
}
