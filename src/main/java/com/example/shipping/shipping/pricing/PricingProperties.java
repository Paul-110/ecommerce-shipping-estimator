package com.example.shipping.shipping.pricing;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Data
@Configuration
@ConfigurationProperties(prefix = "pricing")
public class PricingProperties {

    private BigDecimal baseCharge = new BigDecimal("10.00");
    private BigDecimal expressRatePerKg = new BigDecimal("1.20");
    private BigDecimal gstRate = new BigDecimal("0.18");
    private BigDecimal fuelSurchargeMultiplier = new BigDecimal("1.05");
    private BigDecimal freeShippingThreshold = new BigDecimal("20000.00");
    private BigDecimal minimumTransportCharge = new BigDecimal("50.00");

}
