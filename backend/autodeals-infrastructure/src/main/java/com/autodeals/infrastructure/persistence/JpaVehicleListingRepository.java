package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.ListingStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaVehicleListingRepository
        extends JpaRepository<VehicleListing, UUID>, JpaSpecificationExecutor<VehicleListing> {

    List<VehicleListing> findBySellerId(UUID sellerId);

    List<VehicleListing> findByStatus(ListingStatus status);

    long countByStatus(ListingStatus status);
}
