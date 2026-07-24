package com.autodeals.domain.enums;

/** High-level vehicle category used for admin reporting filters. */
public enum VehicleCategory {
    CAR,
    TRUCK,
    MOTORCYCLE;

    public static VehicleCategory fromBodyType(BodyType bodyType) {
        if (bodyType == null) {
            return CAR;
        }
        return switch (bodyType) {
            case PICKUP, VAN -> TRUCK;
            case MOTORCYCLE -> MOTORCYCLE;
            default -> CAR;
        };
    }

    public static boolean matches(BodyType bodyType, VehicleCategory category) {
        if (category == null) {
            return true;
        }
        return fromBodyType(bodyType) == category;
    }
}
