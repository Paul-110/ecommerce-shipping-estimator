package com.example.shipping.shipping;

import org.springframework.stereotype.Component;

@Component
public class TruckStrategy extends AbstractTransportStrategy {

    private static final double RATE_PER_KM_PER_KG = 5.0;

    @Override
    protected double getRatePerKmPerKg() {
        return RATE_PER_KM_PER_KG;
    }

    @Override
    public String getTransportMode() {
        return "TRUCK";
    }
}
