package com.autodeals.infrastructure.persistence;

import com.autodeals.application.dto.SearchFilterRequest;
import com.autodeals.application.port.VehicleListingRepository;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.ListingStatus;
import com.autodeals.infrastructure.search.VehicleListingSpecifications;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class VehicleListingRepositoryAdapter implements VehicleListingRepository {

    private final JpaVehicleListingRepository jpa;

    public VehicleListingRepositoryAdapter(JpaVehicleListingRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public VehicleListing save(VehicleListing listing) {
        return jpa.save(listing);
    }

    @Override
    public Optional<VehicleListing> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public List<VehicleListing> findBySellerId(UUID sellerId) {
        return jpa.findBySellerId(sellerId);
    }

    @Override
    public List<VehicleListing> findByStatus(ListingStatus status) {
        return jpa.findByStatus(status);
    }

    @Override
    public List<VehicleListing> search(SearchFilterRequest filter) {
        Specification<VehicleListing> spec = VehicleListingSpecifications.from(filter);
        return jpa.findAll(spec, PageRequest.of(filter.getPage(), filter.getSize(),
                VehicleListingSpecifications.sort(filter.getSortBy()))).getContent();
    }

    @Override
    public long countSearch(SearchFilterRequest filter) {
        return jpa.count(VehicleListingSpecifications.from(filter));
    }

    @Override
    public long countByStatus(ListingStatus status) {
        return jpa.countByStatus(status);
    }

    @Override
    public void delete(VehicleListing listing) {
        jpa.delete(listing);
    }
}
