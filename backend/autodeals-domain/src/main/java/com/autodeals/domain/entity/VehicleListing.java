package com.autodeals.domain.entity;

import com.autodeals.domain.enums.BodyType;
import com.autodeals.domain.enums.FuelType;
import com.autodeals.domain.enums.ListingStatus;
import com.autodeals.domain.enums.TransmissionType;
import com.autodeals.domain.valueobject.GeoLocation;
import com.autodeals.domain.valueobject.Money;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "vehicle_listings", indexes = {
        @Index(name = "idx_listing_status", columnList = "status"),
        @Index(name = "idx_listing_price", columnList = "price"),
        @Index(name = "idx_listing_year", columnList = "vehicle_year"),
        @Index(name = "idx_listing_postcode", columnList = "postcode")
})
public class VehicleListing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "make_id", nullable = false)
    private Make make;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private Model model;

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(nullable = false)
    private String description;

    @Column(name = "vehicle_year", nullable = false)
    private int year;

    @Column(nullable = false)
    private int mileage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency = "GBP";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FuelType fuelType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransmissionType transmission;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BodyType bodyType;

    private Integer doors;
    private Integer seats;

    @Column(length = 50)
    private String colour;

    @Column(precision = 4, scale = 1)
    private BigDecimal engineSize;

    @Column(name = "co2_emissions")
    private Integer co2Emissions;

    @Column(name = "previous_owners")
    private Integer previousOwners;

    @Column(length = 500)
    private String serviceHistory;

    private LocalDate motExpiry;

    @Column(length = 20)
    private String registration;

    @Column(length = 17)
    private String vin;

    @ElementCollection
    @CollectionTable(name = "listing_image_urls", joinColumns = @JoinColumn(name = "listing_id"))
    @Column(name = "image_url", nullable = false)
    @OrderColumn(name = "sort_order")
    private List<String> imageUrls = new ArrayList<>();

    private Double latitude;
    private Double longitude;

    @Column(length = 20)
    private String postcode;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String region;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ListingStatus status = ListingStatus.DRAFT;

    @Column(nullable = false)
    private long viewCount = 0L;

    @Column(nullable = false)
    private boolean featured = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    protected VehicleListing() {
    }

    public VehicleListing(User seller, Make make, Model model, String title, String description,
                          int year, int mileage, BigDecimal price, String currency,
                          FuelType fuelType, TransmissionType transmission, BodyType bodyType) {
        this.seller = seller;
        this.make = make;
        this.model = model;
        this.title = title;
        this.description = description;
        this.year = year;
        this.mileage = mileage;
        this.price = price;
        this.currency = currency != null ? currency : "GBP";
        this.fuelType = fuelType;
        this.transmission = transmission;
        this.bodyType = bodyType;
    }

    public void publish() {
        if (this.status != ListingStatus.DRAFT && this.status != ListingStatus.EXPIRED) {
            throw new IllegalStateException("Only draft or expired listings can be published");
        }
        this.status = ListingStatus.ACTIVE;
        touch();
    }

    public void markSold() {
        this.status = ListingStatus.SOLD;
        touch();
    }

    public void reserve() {
        if (this.status != ListingStatus.ACTIVE) {
            throw new IllegalStateException("Only active listings can be reserved");
        }
        this.status = ListingStatus.RESERVED;
        touch();
    }

    public void remove() {
        this.status = ListingStatus.REMOVED;
        touch();
    }

    public void flag() {
        this.status = ListingStatus.FLAGGED;
        touch();
    }

    public void incrementViewCount() {
        this.viewCount++;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
        touch();
    }

    public void updatePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        this.price = newPrice;
        touch();
    }

    public void updateLocation(Double latitude, Double longitude, String postcode, String city, String region) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.postcode = postcode;
        this.city = city;
        this.region = region;
        touch();
    }

    public void addImageUrl(String url) {
        if (url != null && !url.isBlank()) {
            this.imageUrls.add(url);
            touch();
        }
    }

    public void clearImageUrls() {
        this.imageUrls.clear();
        touch();
    }

    public Money priceAsMoney() {
        return new Money(price, currency);
    }

    public GeoLocation toGeoLocation() {
        if (latitude == null || longitude == null) {
            return null;
        }
        return new GeoLocation(latitude, longitude, postcode, city, region);
    }

    public boolean isActive() {
        return status == ListingStatus.ACTIVE;
    }

    public boolean isOwnedBy(UUID userId) {
        return seller != null && seller.getId() != null && seller.getId().equals(userId);
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        touch();
    }

    public UUID getId() {
        return id;
    }

    public User getSeller() {
        return seller;
    }

    public Make getMake() {
        return make;
    }

    public Model getModel() {
        return model;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        touch();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        touch();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
        touch();
    }

    public int getMileage() {
        return mileage;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
        touch();
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public void setFuelType(FuelType fuelType) {
        this.fuelType = fuelType;
        touch();
    }

    public TransmissionType getTransmission() {
        return transmission;
    }

    public void setTransmission(TransmissionType transmission) {
        this.transmission = transmission;
        touch();
    }

    public BodyType getBodyType() {
        return bodyType;
    }

    public void setBodyType(BodyType bodyType) {
        this.bodyType = bodyType;
        touch();
    }

    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
        touch();
    }

    public Integer getSeats() {
        return seats;
    }

    public void setSeats(Integer seats) {
        this.seats = seats;
        touch();
    }

    public String getColour() {
        return colour;
    }

    public void setColour(String colour) {
        this.colour = colour;
        touch();
    }

    public BigDecimal getEngineSize() {
        return engineSize;
    }

    public void setEngineSize(BigDecimal engineSize) {
        this.engineSize = engineSize;
        touch();
    }

    public Integer getCo2Emissions() {
        return co2Emissions;
    }

    public void setCo2Emissions(Integer co2Emissions) {
        this.co2Emissions = co2Emissions;
        touch();
    }

    public Integer getPreviousOwners() {
        return previousOwners;
    }

    public void setPreviousOwners(Integer previousOwners) {
        this.previousOwners = previousOwners;
        touch();
    }

    public String getServiceHistory() {
        return serviceHistory;
    }

    public void setServiceHistory(String serviceHistory) {
        this.serviceHistory = serviceHistory;
        touch();
    }

    public LocalDate getMotExpiry() {
        return motExpiry;
    }

    public void setMotExpiry(LocalDate motExpiry) {
        this.motExpiry = motExpiry;
        touch();
    }

    public String getRegistration() {
        return registration;
    }

    public void setRegistration(String registration) {
        this.registration = registration;
        touch();
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
        touch();
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls != null ? new ArrayList<>(imageUrls) : new ArrayList<>();
        touch();
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getPostcode() {
        return postcode;
    }

    public String getCity() {
        return city;
    }

    public String getRegion() {
        return region;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public void setStatus(ListingStatus status) {
        this.status = status;
        touch();
    }

    public long getViewCount() {
        return viewCount;
    }

    public boolean isFeatured() {
        return featured;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
