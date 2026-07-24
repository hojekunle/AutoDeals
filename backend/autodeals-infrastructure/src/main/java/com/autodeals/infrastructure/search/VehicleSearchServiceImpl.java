package com.autodeals.infrastructure.search;

import com.autodeals.application.dto.PageResponse;
import com.autodeals.application.dto.SearchFilterRequest;
import com.autodeals.application.dto.VehicleListingDto;
import com.autodeals.application.exception.NotFoundException;
import com.autodeals.application.port.VehicleListingRepository;
import com.autodeals.application.service.VehicleSearchService;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.infrastructure.mapper.DtoMapper;
import com.autodeals.infrastructure.persistence.JpaVehicleListingRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleSearchServiceImpl implements VehicleSearchService {

    private final JpaVehicleListingRepository jpaListingRepository;
    private final VehicleListingRepository listingRepository;
    private final DtoMapper mapper;

    public VehicleSearchServiceImpl(JpaVehicleListingRepository jpaListingRepository,
                                    VehicleListingRepository listingRepository,
                                    DtoMapper mapper) {
        this.jpaListingRepository = jpaListingRepository;
        this.listingRepository = listingRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VehicleListingDto> search(SearchFilterRequest filter) {
        Page<VehicleListing> page = jpaListingRepository.findAll(
                VehicleListingSpecifications.from(filter),
                PageRequest.of(filter.getPage(), filter.getSize(),
                        VehicleListingSpecifications.sort(filter.getSortBy())));
        List<VehicleListingDto> content = page.getContent().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
        return PageResponse.of(content, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleListingDto getById(UUID listingId) {
        return mapper.toDto(listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("VehicleListing", listingId)));
    }

    @Override
    @Transactional
    public VehicleListingDto getByIdAndIncrementViews(UUID listingId) {
        VehicleListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("VehicleListing", listingId));
        listing.incrementViewCount();
        return mapper.toDto(listingRepository.save(listing));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VehicleListingDto> findBySeller(UUID sellerId, int page, int size) {
        List<VehicleListing> all = listingRepository.findBySellerId(sellerId);
        int from = Math.min(page * size, all.size());
        int to = Math.min(from + size, all.size());
        List<VehicleListingDto> content = all.subList(from, to).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
        return PageResponse.of(content, page, size, all.size());
    }
}
