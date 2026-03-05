package com.example.shipping.distance;

public interface DistanceStrategy {
    double calculateDistance(double lat1, double lon1, double lat2, double lon2);

    String getStrategyName();
}
