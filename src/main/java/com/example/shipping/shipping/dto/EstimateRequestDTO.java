package com.example.shipping.shipping.dto;

import com.example.shipping.shipping.delivery.DeliverySpeed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstimateRequestDTO {
    @NotNull(message = "Seller ID is mandatory")
    private Long sellerId;

    @NotNull(message = "Customer Latitude is mandatory")
    private Double customerLat;

    @NotNull(message = "Customer Longitude is mandatory")
    private Double customerLng;

    @Valid
    @NotEmpty(message = "At least one item is required for estimation")
    private List<EstimateItemDTO> items;

    @NotNull(message = "Delivery speed is mandatory")
    private DeliverySpeed deliverySpeed;
}
