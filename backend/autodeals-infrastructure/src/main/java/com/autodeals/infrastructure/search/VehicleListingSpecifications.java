package com.autodeals.infrastructure.search;

import com.autodeals.application.dto.SearchFilterRequest;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.ListingStatus;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

/**
 * Dynamic JPA Specifications for vehicle search.
 * Geo-radius uses Haversine formula (miles) via Criteria API.
 */
public final class VehicleListingSpecifications {

    private static final double EARTH_RADIUS_MILES = 3958.8;

    private VehicleListingSpecifications() {
    }

    public static Specification<VehicleListing> from(SearchFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), ListingStatus.ACTIVE));

            if (StringUtils.hasText(filter.getMake())) {
                predicates.add(cb.equal(cb.lower(root.get("make").get("name")),
                        filter.getMake().toLowerCase()));
            }
            if (StringUtils.hasText(filter.getModel())) {
                predicates.add(cb.equal(cb.lower(root.get("model").get("name")),
                        filter.getModel().toLowerCase()));
            }
            if (filter.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }
            if (filter.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }
            if (filter.getMinYear() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("year"), filter.getMinYear()));
            }
            if (filter.getMaxYear() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("year"), filter.getMaxYear()));
            }
            if (filter.getFuelType() != null) {
                predicates.add(cb.equal(root.get("fuelType"), filter.getFuelType()));
            }
            if (filter.getTransmission() != null) {
                predicates.add(cb.equal(root.get("transmission"), filter.getTransmission()));
            }
            if (filter.getBodyType() != null) {
                predicates.add(cb.equal(root.get("bodyType"), filter.getBodyType()));
            }
            if (StringUtils.hasText(filter.getColour())) {
                predicates.add(cb.equal(cb.lower(root.get("colour")), filter.getColour().toLowerCase()));
            }
            if (filter.getMinMileage() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("mileage"), filter.getMinMileage()));
            }
            if (filter.getMaxMileage() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("mileage"), filter.getMaxMileage()));
            }
            if (filter.getDoors() != null) {
                predicates.add(cb.equal(root.get("doors"), filter.getDoors()));
            }
            if (filter.getSeats() != null) {
                predicates.add(cb.equal(root.get("seats"), filter.getSeats()));
            }
            if (StringUtils.hasText(filter.getKeywords())) {
                String pattern = "%" + filter.getKeywords().toLowerCase() + "%";
                Join<Object, Object> makeJoin = root.join("make");
                Join<Object, Object> modelJoin = root.join("model");
                // Avoid LOWER/LIKE on @Lob description — breaks on H2.
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(makeJoin.get("name")), pattern),
                        cb.like(cb.lower(modelJoin.get("name")), pattern)
                ));
            }
            if (filter.getFeatured() != null) {
                predicates.add(cb.equal(root.get("featured"), filter.getFeatured()));
            }
            if (StringUtils.hasText(filter.getPostcode()) && filter.getRadiusMiles() == null) {
                predicates.add(cb.equal(cb.upper(root.get("postcode")), filter.getPostcode().toUpperCase()));
            }

            if (filter.getLatitude() != null && filter.getLongitude() != null
                    && filter.getRadiusMiles() != null && filter.getRadiusMiles() > 0) {
                predicates.add(cb.isNotNull(root.get("latitude")));
                predicates.add(cb.isNotNull(root.get("longitude")));

                // Haversine distance in miles
                Expression<Double> latRad = cb.function("radians", Double.class, root.get("latitude"));
                Expression<Double> lonRad = cb.function("radians", Double.class, root.get("longitude"));
                Expression<Double> filterLat = cb.literal(Math.toRadians(filter.getLatitude()));
                Expression<Double> filterLon = cb.literal(Math.toRadians(filter.getLongitude()));

                Expression<Double> dLat = cb.diff(latRad, filterLat);
                Expression<Double> dLon = cb.diff(lonRad, filterLon);

                Expression<Double> a = cb.sum(
                        cb.prod(cb.function("sin", Double.class, cb.quot(dLat, cb.literal(2.0))),
                                cb.function("sin", Double.class, cb.quot(dLat, cb.literal(2.0)))),
                        cb.prod(
                                cb.prod(cb.function("cos", Double.class, filterLat),
                                        cb.function("cos", Double.class, latRad)),
                                cb.prod(cb.function("sin", Double.class, cb.quot(dLon, cb.literal(2.0))),
                                        cb.function("sin", Double.class, cb.quot(dLon, cb.literal(2.0))))
                        )
                );

                Expression<Double> c = cb.prod(cb.literal(2.0),
                        cb.function("atan2", Double.class,
                                cb.function("sqrt", Double.class, a),
                                cb.function("sqrt", Double.class, cb.diff(cb.literal(1.0), a))));

                Expression<Double> distance = cb.prod(cb.literal(EARTH_RADIUS_MILES), c);
                predicates.add(cb.lessThanOrEqualTo(distance, filter.getRadiusMiles()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static Sort sort(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sortBy) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "year_asc" -> Sort.by(Sort.Direction.ASC, "year");
            case "year_desc" -> Sort.by(Sort.Direction.DESC, "year");
            case "mileage_asc" -> Sort.by(Sort.Direction.ASC, "mileage");
            case "mileage_desc" -> Sort.by(Sort.Direction.DESC, "mileage");
            case "createdAt_asc" -> Sort.by(Sort.Direction.ASC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }
}
