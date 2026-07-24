package com.autodeals.api.controller;

import com.autodeals.domain.service.FeeSchedule;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fees")
public class FeesController {

    @GetMapping("/schedule")
    public ResponseEntity<Map<String, Object>> schedule() {
        return ResponseEntity.ok(Map.of(
                "description", FeeSchedule.describeTier(),
                "tiers", List.of(
                        Map.of(
                                "label", "Under £5,000",
                                "minExclusive", BigDecimal.ZERO,
                                "maxExclusive", FeeSchedule.TIER1_MAX,
                                "serviceCharge", FeeSchedule.TIER1_FEE,
                                "deposit", FeeSchedule.TIER1_FEE
                        ),
                        Map.of(
                                "label", "£5,000 – £10,000",
                                "minInclusive", FeeSchedule.TIER1_MAX,
                                "maxInclusive", FeeSchedule.TIER2_MAX,
                                "serviceCharge", FeeSchedule.TIER2_FEE,
                                "deposit", FeeSchedule.TIER2_FEE
                        ),
                        Map.of(
                                "label", "Over £10,000",
                                "minExclusive", FeeSchedule.TIER2_MAX,
                                "serviceCharge", FeeSchedule.TIER3_FEE,
                                "deposit", FeeSchedule.TIER3_FEE
                        )
                ),
                "escrowNote",
                "Checkout charges the escrow deposit plus the flat service charge. "
                        + "The remainder of the vehicle price is paid when buyer and seller meet; "
                        + "AutoDeals then notifies both parties so the seller can hand over the car."
        ));
    }

    @GetMapping("/quote")
    public ResponseEntity<Map<String, Object>> quote(@RequestParam BigDecimal vehicleValue) {
        BigDecimal serviceCharge = FeeSchedule.serviceChargeFor(vehicleValue);
        BigDecimal deposit = FeeSchedule.depositFor(vehicleValue);
        BigDecimal remainder = vehicleValue.subtract(deposit).max(BigDecimal.ZERO);
        return ResponseEntity.ok(Map.of(
                "vehicleValue", vehicleValue,
                "serviceCharge", serviceCharge,
                "deposit", deposit,
                "amountDueNow", deposit.add(serviceCharge),
                "remainder", remainder,
                "totalWithFees", vehicleValue.add(serviceCharge)
        ));
    }
}
