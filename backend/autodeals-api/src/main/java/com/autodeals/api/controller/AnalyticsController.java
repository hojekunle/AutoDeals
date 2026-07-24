package com.autodeals.api.controller;

import com.autodeals.application.dto.AdminDashboardMetrics;
import com.autodeals.application.dto.UserDashboardMetrics;
import com.autodeals.application.service.AnalyticsQueryService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsQueryService analyticsQueryService;

    public AnalyticsController(AnalyticsQueryService analyticsQueryService) {
        this.analyticsQueryService = analyticsQueryService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDashboardMetrics> myDashboard(Authentication auth) {
        return ResponseEntity.ok(analyticsQueryService.getUserDashboard(UUID.fromString(auth.getName())));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminDashboardMetrics> adminDashboard() {
        return ResponseEntity.ok(analyticsQueryService.getAdminDashboard());
    }
}
