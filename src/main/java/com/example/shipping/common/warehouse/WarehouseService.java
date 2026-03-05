package com.example.shipping.common.warehouse;

import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.exception.WarehouseNotFoundException;
import com.example.shipping.common.repository.WarehouseRepository;
import com.example.shipping.distance.DistanceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    @Cacheable(value = "nearestWarehouseCache", key = "#sellerLat + '-' + #sellerLon")
    public Warehouse findNearestWarehouse(double sellerLat, double sellerLon) {
        log.debug("Finding nearest warehouse for coordinates [{}, {}]", sellerLat, sellerLon);
        List<Warehouse> warehouses = warehouseRepository.findAll();

        if (warehouses.isEmpty()) {
            log.error("No warehouses found in the database. Cannot calculate nearest warehouse.");
            throw new WarehouseNotFoundException("No warehouses found in the system.");
        }

        return warehouses.stream()
                .min(Comparator.comparingDouble(w -> DistanceUtil.calculateDistanceInKm(sellerLat, sellerLon,
                        w.getLatitude(), w.getLongitude())))
                .orElseThrow(() -> new WarehouseNotFoundException("Failed to determine nearest warehouse."));
    }
}
