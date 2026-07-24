package com.autodeals.application.service;

import com.autodeals.application.dto.PageResponse;
import com.autodeals.application.dto.SearchFilterRequest;
import com.autodeals.application.dto.VehicleListingDto;
import java.util.UUID;

public interface VehicleSearchService {

    PageResponse<VehicleListingDto> search(SearchFilterRequest filter);

    VehicleListingDto getById(UUID listingId);

    VehicleListingDto getByIdAndIncrementViews(UUID listingId);

    PageResponse<VehicleListingDto> findBySeller(UUID sellerId, int page, int size);
}
