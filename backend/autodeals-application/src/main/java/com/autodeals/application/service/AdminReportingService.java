package com.autodeals.application.service;

import com.autodeals.application.dto.AdminSalesReportDto;
import com.autodeals.domain.enums.VehicleCategory;

public interface AdminReportingService {

    AdminSalesReportDto getSalesReport(VehicleCategory category, int page, int size);
}
