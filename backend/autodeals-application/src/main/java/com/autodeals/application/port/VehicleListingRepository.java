package com.autodeals.application.port;

import com.autodeals.application.dto.SearchFilterRequest;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.ListingStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VehicleListingRepository {

    VehicleListing save(VehicleListing listing);

    Optional<VehicleListing> findById(UUID id);

    List<VehicleListing> findBySellerId(UUID sellerId);

    List<VehicleListing> findByStatus(ListingStatus status);

    List<VehicleListing> search(SearchFilterRequest filter);

    long countSearch(SearchFilterRequest filter);

    long countByStatus(ListingStatus status);

    void delete(VehicleListing listing);
}
