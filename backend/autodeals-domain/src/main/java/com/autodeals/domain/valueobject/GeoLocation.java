package com.autodeals.domain.valueobject;

import java.util.Objects;

public final class GeoLocation {
    private final double latitude;
    private final double longitude;
    private final String postcode;
    private final String city;
    private final String region;

    public GeoLocation(double latitude, double longitude, String postcode, String city, String region) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Invalid latitude");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid longitude");
        }
        this.latitude = latitude;
        this.longitude = longitude;
        this.postcode = postcode;
        this.city = city;
        this.region = region;
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }

    public String postcode() {
        return postcode;
    }

    public String city() {
        return city;
    }

    public String region() {
        return region;
    }

    /** Haversine distance in miles. */
    public double distanceMilesTo(GeoLocation other) {
        double earthRadius = 3958.8;
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GeoLocation that)) return false;
        return Double.compare(that.latitude, latitude) == 0
                && Double.compare(that.longitude, longitude) == 0
                && Objects.equals(postcode, that.postcode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude, postcode);
    }
}
