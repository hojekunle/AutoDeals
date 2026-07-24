package com.autodeals.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Flat AutoDeals service charge and escrow deposit schedule by vehicle value.
 * <ul>
 *   <li>Below £5,000 — £0</li>
 *   <li>£5,000–£10,000 inclusive — £300</li>
 *   <li>Above £10,000 — £400</li>
 * </ul>
 */
public final class FeeSchedule {

    public static final BigDecimal TIER1_MAX = new BigDecimal("5000.00");
    public static final BigDecimal TIER2_MAX = new BigDecimal("10000.00");
    public static final BigDecimal TIER1_FEE = BigDecimal.ZERO;
    public static final BigDecimal TIER2_FEE = new BigDecimal("300.00");
    public static final BigDecimal TIER3_FEE = new BigDecimal("400.00");

    private FeeSchedule() {
    }

    public static BigDecimal flatChargeFor(BigDecimal vehicleValue) {
        if (vehicleValue == null || vehicleValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Vehicle value must be non-negative");
        }
        BigDecimal value = vehicleValue.setScale(2, RoundingMode.HALF_UP);
        if (value.compareTo(TIER1_MAX) < 0) {
            return TIER1_FEE;
        }
        if (value.compareTo(TIER2_MAX) <= 0) {
            return TIER2_FEE;
        }
        return TIER3_FEE;
    }

    /** Service charge and escrow deposit use the same tier table. */
    public static BigDecimal serviceChargeFor(BigDecimal vehicleValue) {
        return flatChargeFor(vehicleValue);
    }

    public static BigDecimal depositFor(BigDecimal vehicleValue) {
        return flatChargeFor(vehicleValue);
    }

    public static String describeTier() {
        return "Cars under £5,000: free. Cars £5,000–£10,000: £300. Cars over £10,000: £400.";
    }
}
