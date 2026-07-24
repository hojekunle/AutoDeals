package com.autodeals.application.service;

import com.autodeals.application.dto.VehicleListingDto;
import com.autodeals.domain.entity.PlatformFeeConfig;
import com.autodeals.domain.enums.DisputeStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface AdminService {

    void banUser(UUID userId, String reason, UUID adminId);

    void unbanUser(UUID userId, UUID adminId);

    VehicleListingDto flagListing(UUID listingId, UUID adminId);

    VehicleListingDto removeListing(UUID listingId, UUID adminId);

    void resolveReport(UUID reportId, UUID adminId);

    void resolveDispute(UUID disputeId, DisputeStatus resolution, String notes, UUID adminId);

    PlatformFeeConfig updatePlatformFee(BigDecimal feePercent, BigDecimal minFee,
                                        BigDecimal maxFee, UUID adminId);

    PlatformFeeConfig getActiveFeeConfig();

    List<VehicleListingDto> getFlaggedListings();

    long countUnresolvedReports();
}
