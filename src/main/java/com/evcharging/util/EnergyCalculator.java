package com.evcharging.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Performs realistic EV charging energy, battery SOC %, and billing calculations.
 * Formula:
 *   Energy (kWh) = Charger Power (kW) * (Elapsed Seconds / 3600)
 *   Cost (INR)   = Energy (kWh) * Price per kWh
 */
public final class EnergyCalculator {

    private static final BigDecimal SECONDS_PER_HOUR = BigDecimal.valueOf(3600);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private EnergyCalculator() {
    }

    public static BigDecimal calculateEnergyKwh(BigDecimal powerCapacityKw, long elapsedSeconds) {
        if (powerCapacityKw == null || elapsedSeconds <= 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return powerCapacityKw
                .multiply(BigDecimal.valueOf(elapsedSeconds))
                .divide(SECONDS_PER_HOUR, 4, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateCost(BigDecimal energyKwh, BigDecimal pricePerKwh) {
        if (energyKwh == null || pricePerKwh == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return energyKwh
                .multiply(pricePerKwh)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateSocPercent(BigDecimal initialSocPercent,
                                                 BigDecimal energyKwh,
                                                 BigDecimal batteryCapacityKwh) {
        if (batteryCapacityKwh == null || batteryCapacityKwh.compareTo(BigDecimal.ZERO) <= 0) {
            return initialSocPercent == null ? BigDecimal.ZERO : initialSocPercent;
        }
        BigDecimal deltaPercent = energyKwh
                .divide(batteryCapacityKwh, 6, RoundingMode.HALF_UP)
                .multiply(HUNDRED);
        BigDecimal newSoc = initialSocPercent.add(deltaPercent).setScale(2, RoundingMode.HALF_UP);
        if (newSoc.compareTo(HUNDRED) > 0) {
            return HUNDRED.setScale(2, RoundingMode.HALF_UP);
        }
        return newSoc;
    }

    public static BigDecimal maxEnergyForRemainingSoc(BigDecimal initialSocPercent, BigDecimal batteryCapacityKwh) {
        BigDecimal remainingPercent = HUNDRED.subtract(initialSocPercent);
        if (remainingPercent.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return batteryCapacityKwh
                .multiply(remainingPercent)
                .divide(HUNDRED, 4, RoundingMode.HALF_UP);
    }

    public static String formatDuration(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
