package com.example.shipping.distance;

import org.springframework.stereotype.Component;

@Component
public class HaversineDistanceStrategy implements DistanceStrategy {

    @Override
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        return DistanceUtil.calculateDistanceInKm(lat1, lon1, lat2, lon2);
    }

    @Override
    public String getStrategyName() {
        return "Haversine (Crow-flies)";
    }
}
