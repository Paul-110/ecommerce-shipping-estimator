package com.example.shipping.common.warehouse;

import com.example.shipping.common.dto.NearestWarehouseResponseDTO;
import com.example.shipping.common.dto.WarehouseLocationDTO;
import com.example.shipping.common.entity.Seller;
import com.example.shipping.common.entity.Warehouse;
import com.example.shipping.common.exception.SellerNotFoundException;
import com.example.shipping.common.repository.SellerRepository;
import com.example.shipping.common.warehouse.WarehouseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;
    private final SellerRepository sellerRepository;

    @GetMapping("/nearest")
    public ResponseEntity<NearestWarehouseResponseDTO> getNearestWarehouse(
            @RequestParam Long sellerId,
            @RequestParam(required = false) Long productId) {

        log.info("Received request for nearest warehouse. Seller ID: {}, Product ID: {}", sellerId, productId);

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new SellerNotFoundException("Seller not found with ID: " + sellerId));

        Warehouse nearest = warehouseService.findNearestWarehouse(seller.getLatitude(), seller.getLongitude());

        WarehouseLocationDTO locationDTO = WarehouseLocationDTO.builder()
                .lat(nearest.getLatitude())
                .longitude(nearest.getLongitude())
                .build();

        NearestWarehouseResponseDTO responseDTO = NearestWarehouseResponseDTO.builder()
                .warehouseId(nearest.getId())
                .warehouseLocation(locationDTO)
                .build();

        return ResponseEntity.ok(responseDTO);
    }
}
