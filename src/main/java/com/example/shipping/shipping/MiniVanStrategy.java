package com.example.shipping.shipping;

import org.springframework.stereotype.Component;

@Component
public class MiniVanStrategy extends AbstractTransportStrategy {

    private static final double RATE_PER_KM_PER_KG = 2.5;

    @Override
    protected double getRatePerKmPerKg() {
        return RATE_PER_KM_PER_KG;
    }

    @Override
    public String getTransportMode() {
        return "MINI_VAN";
    }
}
