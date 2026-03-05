package com.example.shipping.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Data
@Configuration
@ConfigurationProperties(prefix = "shipping.pricing")
public class PricingConfig {

    private BigDecimal baseCourierCharge = new BigDecimal("10.00");
    private BigDecimal expressSurchargePerKg = new BigDecimal("1.20");

}
