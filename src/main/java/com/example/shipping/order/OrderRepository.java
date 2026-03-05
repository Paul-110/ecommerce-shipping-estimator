package com.example.shipping.order;

import com.example.shipping.order.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o.deliverySpeed as speed, COUNT(o) as orderCount, SUM(o.finalShippingCharge) as totalCost " +
            "FROM Order o WHERE o.seller.id = :sellerId GROUP BY o.deliverySpeed")
    List<ShippingCostProjection> findShippingCostsBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT AVG(o.finalShippingCharge) FROM Order o")
    Double getAverageShippingCharge();
}
