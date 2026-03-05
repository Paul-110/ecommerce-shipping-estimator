package com.example.shipping.shipping;

public abstract class AbstractTransportStrategy implements TransportStrategy {

    protected abstract double getRatePerKmPerKg();

    @Override
    public double calculateCharge(double distanceKm, double weightKg) {
        return distanceKm * weightKg * getRatePerKmPerKg();
    }
}
