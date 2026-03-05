package com.example.shipping.shipping;

public class TransportStrategyFactory {

    private static final double MINI_VAN_MAX_DISTANCE_KM = 100.0;
    private static final double TRUCK_MAX_DISTANCE_KM = 500.0;

    public static TransportStrategy getStrategy(double distanceKm) {
        if (distanceKm <= MINI_VAN_MAX_DISTANCE_KM) {
            return new MiniVanStrategy();
        } else if (distanceKm <= TRUCK_MAX_DISTANCE_KM) {
            return new TruckStrategy();
        } else {
            return new AeroplaneStrategy();
        }
    }
}
