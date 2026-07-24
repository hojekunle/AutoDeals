package com.autodeals.api.controller;

import com.autodeals.application.dto.AdminSalesReportDto;
import com.autodeals.application.dto.VehicleListingDto;
import com.autodeals.application.service.AdminReportingService;
import com.autodeals.application.service.AdminService;
import com.autodeals.domain.entity.PlatformFeeConfig;
import com.autodeals.domain.enums.DisputeStatus;
import com.autodeals.domain.enums.VehicleCategory;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final AdminReportingService reportingService;

    public AdminController(AdminService adminService, AdminReportingService reportingService) {
        this.adminService = adminService;
        this.reportingService = reportingService;
    }

    @PostMapping("/users/{userId}/ban")
    public ResponseEntity<Void> ban(@PathVariable UUID userId,
                                    @RequestBody Map<String, String> body,
                                    Authentication auth) {
        adminService.banUser(userId, body.getOrDefault("reason", "Banned by admin"),
                UUID.fromString(auth.getName()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{userId}/unban")
    public ResponseEntity<Void> unban(@PathVariable UUID userId, Authentication auth) {
        adminService.unbanUser(userId, UUID.fromString(auth.getName()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/listings/{listingId}/flag")
    public ResponseEntity<VehicleListingDto> flag(@PathVariable UUID listingId, Authentication auth) {
        return ResponseEntity.ok(adminService.flagListing(listingId, UUID.fromString(auth.getName())));
    }

    @PostMapping("/listings/{listingId}/remove")
    public ResponseEntity<VehicleListingDto> remove(@PathVariable UUID listingId, Authentication auth) {
        return ResponseEntity.ok(adminService.removeListing(listingId, UUID.fromString(auth.getName())));
    }

    @GetMapping("/listings/flagged")
    public ResponseEntity<List<VehicleListingDto>> flagged() {
        return ResponseEntity.ok(adminService.getFlaggedListings());
    }

    @PostMapping("/reports/{reportId}/resolve")
    public ResponseEntity<Void> resolveReport(@PathVariable UUID reportId, Authentication auth) {
        adminService.resolveReport(reportId, UUID.fromString(auth.getName()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/disputes/{disputeId}/resolve")
    public ResponseEntity<Void> resolveDispute(@PathVariable UUID disputeId,
                                               @RequestBody ResolveDisputeRequest request,
                                               Authentication auth) {
        adminService.resolveDispute(disputeId, request.resolution(), request.notes(),
                UUID.fromString(auth.getName()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/fees")
    public ResponseEntity<PlatformFeeConfig> getFees() {
        return ResponseEntity.ok(adminService.getActiveFeeConfig());
    }

    @PutMapping("/fees")
    public ResponseEntity<PlatformFeeConfig> updateFees(@RequestBody FeeUpdateRequest request,
                                                        Authentication auth) {
        return ResponseEntity.ok(adminService.updatePlatformFee(
                request.feePercent(), request.minFee(), request.maxFee(),
                UUID.fromString(auth.getName())));
    }

    @GetMapping("/reports/unresolved-count")
    public ResponseEntity<Map<String, Long>> unresolvedReports() {
        return ResponseEntity.ok(Map.of("count", adminService.countUnresolvedReports()));
    }

    @GetMapping("/sales-report")
    public ResponseEntity<AdminSalesReportDto> salesReport(
            @RequestParam(required = false) VehicleCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reportingService.getSalesReport(category, page, size));
    }

    public record ResolveDisputeRequest(DisputeStatus resolution, String notes) {
    }

    public record FeeUpdateRequest(BigDecimal feePercent, BigDecimal minFee, BigDecimal maxFee) {
    }
}
