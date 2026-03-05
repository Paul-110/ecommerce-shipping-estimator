package com.example.shipping.shipping;

public interface TransportStrategy {

    double calculateCharge(double distanceKm, double weightKg);

    String getTransportMode();
}
