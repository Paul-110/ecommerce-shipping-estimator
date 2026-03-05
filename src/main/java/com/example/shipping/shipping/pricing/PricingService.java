package com.example.shipping.shipping.pricing;

import com.example.shipping.shipping.pricing.PricingBreakdown;
import com.example.shipping.shipping.delivery.DeliverySpeed;
import com.example.shipping.shipping.TransportStrategy;
import com.example.shipping.shipping.pricing.PricingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Service
@RequiredArgsConstructor
public class PricingService {

    private final PricingProperties pricingProperties;

    public PricingBreakdown computePrice(double distance, double actualWeight, double volumetricWeight,
            double billableWeight, BigDecimal orderValue, DeliverySpeed speed, TransportStrategy strategy) {

        log.debug("Computing price for distance: {} km, billable weight: {} kg, speed: {}", distance, billableWeight,
                speed);

        BigDecimal baseCharge = pricingProperties.getBaseCharge();
        BigDecimal transportChargeBeforeFuel = calculateTransportCharge(strategy, distance, billableWeight);
        BigDecimal fuelSurchargeAmount = computeFuelSurcharge(transportChargeBeforeFuel);
        BigDecimal transportChargeWithFuel = transportChargeBeforeFuel.add(fuelSurchargeAmount);

        transportChargeWithFuel = transportChargeWithFuel.max(pricingProperties.getMinimumTransportCharge());

        boolean freeShippingApplied = false;

        if (orderValue.compareTo(pricingProperties.getFreeShippingThreshold()) > 0
                && DeliverySpeed.STANDARD.equals(speed)) {
            transportChargeWithFuel = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            freeShippingApplied = true;
        }

        BigDecimal expressSurcharge = calculateExpressSurcharge(speed, billableWeight);

        BigDecimal subtotal = baseCharge.add(transportChargeWithFuel).add(expressSurcharge);
        BigDecimal gst = subtotal.multiply(pricingProperties.getGstRate()).setScale(2, RoundingMode.HALF_UP);

        BigDecimal total = subtotal.add(gst);

        log.debug("Calculated total price: {}", total);

        return new PricingBreakdown(
                orderValue,
                actualWeight,
                volumetricWeight,
                billableWeight,
                baseCharge,
                transportChargeWithFuel,
                fuelSurchargeAmount,
                expressSurcharge,
                gst,
                total,
                freeShippingApplied);
    }

    private BigDecimal calculateTransportCharge(TransportStrategy strategy, double distance, double weight) {
        return BigDecimal.valueOf(strategy.calculateCharge(distance, weight))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal computeFuelSurcharge(BigDecimal transportCharge) {
        BigDecimal surchargeRate = pricingProperties.getFuelSurchargeMultiplier()
                .subtract(BigDecimal.ONE);
        return transportCharge.multiply(surchargeRate).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateExpressSurcharge(DeliverySpeed speed, double weight) {
        if (DeliverySpeed.EXPRESS.equals(speed)) {
            return pricingProperties.getExpressRatePerKg()
                    .multiply(BigDecimal.valueOf(weight))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
