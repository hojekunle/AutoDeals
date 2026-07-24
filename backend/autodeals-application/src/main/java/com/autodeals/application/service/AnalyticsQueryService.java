package com.autodeals.application.service;

import com.autodeals.application.dto.AdminDashboardMetrics;
import com.autodeals.application.dto.UserDashboardMetrics;
import java.util.UUID;

public interface AnalyticsQueryService {

    UserDashboardMetrics getUserDashboard(UUID userId);

    AdminDashboardMetrics getAdminDashboard();
}
