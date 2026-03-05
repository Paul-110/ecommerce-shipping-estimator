package com.example.shipping.shipping.delivery;

import com.example.shipping.shipping.TransportStrategy;
import com.example.shipping.shipping.MiniVanStrategy;
import com.example.shipping.shipping.TruckStrategy;
import com.example.shipping.shipping.AeroplaneStrategy;

import org.springframework.stereotype.Service;

@Service
public class DeliveryEstimatorService {

    public int estimateDeliveryDays(TransportStrategy transportStrategy) {
        if (transportStrategy instanceof AeroplaneStrategy) {
            return 1;
        } else if (transportStrategy instanceof MiniVanStrategy) {
            return 3;
        } else if (transportStrategy instanceof TruckStrategy) {
            return 5;
        }
        return 7; // Default fallback for unknown strategies
    }
}
