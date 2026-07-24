package com.autodeals.api.controller;

import com.autodeals.application.dto.PageResponse;
import com.autodeals.application.dto.VehicleListingDto;
import com.autodeals.application.port.MakeRepository;
import com.autodeals.application.port.UserRepository;
import com.autodeals.application.port.VehicleListingRepository;
import com.autodeals.application.service.VehicleSearchService;
import com.autodeals.domain.entity.Make;
import com.autodeals.domain.entity.Model;
import com.autodeals.domain.entity.User;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.BodyType;
import com.autodeals.domain.enums.FuelType;
import com.autodeals.domain.enums.TransmissionType;
import com.autodeals.infrastructure.mapper.DtoMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleSearchService searchService;
    private final VehicleListingRepository listingRepository;
    private final UserRepository userRepository;
    private final MakeRepository makeRepository;
    private final DtoMapper mapper;

    public VehicleController(VehicleSearchService searchService,
                             VehicleListingRepository listingRepository,
                             UserRepository userRepository,
                             MakeRepository makeRepository,
                             DtoMapper mapper) {
        this.searchService = searchService;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.makeRepository = makeRepository;
        this.mapper = mapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleListingDto> get(@PathVariable UUID id) {
        return ResponseEntity.ok(searchService.getByIdAndIncrementViews(id));
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<PageResponse<VehicleListingDto>> bySeller(
            @PathVariable UUID sellerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(searchService.findBySeller(sellerId, page, size));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEALER','PRIVATE_SELLER','ADMIN')")
    public ResponseEntity<VehicleListingDto> create(@Valid @RequestBody CreateListingRequest request,
                                                    Authentication auth) {
        UUID sellerId = UUID.fromString(auth.getName());
        User seller = userRepository.findById(sellerId).orElseThrow();
        Make make = makeRepository.findById(request.makeId()).orElseThrow();
        Model model = makeRepository.findModelById(request.modelId()).orElseThrow();

        VehicleListing listing = new VehicleListing(
                seller, make, model, request.title(), request.description(),
                request.year(), request.mileage(), request.price(), "GBP",
                request.fuelType(), request.transmission(), request.bodyType()
        );
        listing.setDoors(request.doors());
        listing.setSeats(request.seats());
        listing.setColour(request.colour());
        if (request.imageUrls() != null) {
            request.imageUrls().forEach(listing::addImageUrl);
        }
        if (request.latitude() != null) {
            listing.updateLocation(request.latitude(), request.longitude(),
                    request.postcode(), request.city(), request.region());
        }
        if (Boolean.TRUE.equals(request.publish())) {
            listing.publish();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(listingRepository.save(listing)));
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('DEALER','PRIVATE_SELLER','ADMIN')")
    public ResponseEntity<VehicleListingDto> publish(@PathVariable UUID id, Authentication auth) {
        VehicleListing listing = listingRepository.findById(id).orElseThrow();
        if (!listing.isOwnedBy(UUID.fromString(auth.getName()))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        listing.publish();
        return ResponseEntity.ok(mapper.toDto(listingRepository.save(listing)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEALER','PRIVATE_SELLER','ADMIN')")
    public ResponseEntity<VehicleListingDto> update(@PathVariable UUID id,
                                                  @Valid @RequestBody UpdateListingRequest request,
                                                  Authentication auth) {
        VehicleListing listing = listingRepository.findById(id).orElseThrow();
        UUID ownerId = UUID.fromString(auth.getName());
        if (!listing.isOwnedBy(ownerId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setYear(request.year());
        listing.setMileage(request.mileage());
        listing.updatePrice(request.price());
        listing.setFuelType(request.fuelType());
        listing.setTransmission(request.transmission());
        listing.setBodyType(request.bodyType());
        if (request.doors() != null) {
            listing.setDoors(request.doors());
        }
        if (request.seats() != null) {
            listing.setSeats(request.seats());
        }
        if (request.colour() != null) {
            listing.setColour(request.colour());
        }
        if (request.imageUrls() != null) {
            listing.clearImageUrls();
            request.imageUrls().forEach(listing::addImageUrl);
        }
        if (request.postcode() != null || request.city() != null) {
            listing.updateLocation(
                    request.latitude(),
                    request.longitude(),
                    request.postcode(),
                    request.city(),
                    request.region()
            );
        }
        if (Boolean.TRUE.equals(request.publish()) && listing.getStatus().name().equals("DRAFT")) {
            listing.publish();
        }
        return ResponseEntity.ok(mapper.toDto(listingRepository.save(listing)));
    }

    public record CreateListingRequest(
            @NotNull UUID makeId,
            @NotNull UUID modelId,
            @NotBlank String title,
            @NotBlank String description,
            int year,
            int mileage,
            @NotNull BigDecimal price,
            @NotNull FuelType fuelType,
            @NotNull TransmissionType transmission,
            @NotNull BodyType bodyType,
            Integer doors,
            Integer seats,
            String colour,
            List<String> imageUrls,
            Double latitude,
            Double longitude,
            String postcode,
            String city,
            String region,
            Boolean publish
    ) {
    }

    public record UpdateListingRequest(
            @NotBlank String title,
            @NotBlank String description,
            int year,
            int mileage,
            @NotNull BigDecimal price,
            @NotNull FuelType fuelType,
            @NotNull TransmissionType transmission,
            @NotNull BodyType bodyType,
            Integer doors,
            Integer seats,
            String colour,
            List<String> imageUrls,
            Double latitude,
            Double longitude,
            String postcode,
            String city,
            String region,
            Boolean publish
    ) {
    }
}
