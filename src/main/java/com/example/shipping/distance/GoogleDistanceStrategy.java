package com.example.shipping.distance;

import org.springframework.stereotype.Component;

@Component
public class GoogleDistanceStrategy implements DistanceStrategy {

    @Override
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // Mocked Google Maps API response (usually 1.2x to 1.4x of haversine due to
        // road curvature)
        double haversine = DistanceUtil.calculateDistanceInKm(lat1, lon1, lat2, lon2);
        return haversine * 1.32;
    }

    @Override
    public String getStrategyName() {
        return "Google Maps (Road Distance)";
    }
}
