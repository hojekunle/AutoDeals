package com.autodeals.application.dto;

import com.autodeals.domain.enums.AuctionStatus;
import com.autodeals.domain.enums.BodyType;
import com.autodeals.domain.enums.FuelType;
import com.autodeals.domain.enums.TransmissionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AuctionDto {

    private UUID id;
    private UUID listingId;
    private String listingTitle;
    private String description;
    private String makeName;
    private String modelName;
    private Integer year;
    private Integer mileage;
    private FuelType fuelType;
    private TransmissionType transmission;
    private BodyType bodyType;
    private String colour;
    private Integer doors;
    private Integer seats;
    private Integer previousOwners;
    private String city;
    private String postcode;
    private UUID sellerId;
    private String sellerName;
    private AuctionStatus status;
    private BigDecimal startingBid;
    private BigDecimal reservePrice;
    private BigDecimal currentHighestBid;
    private BigDecimal bidIncrement;
    private BigDecimal minimumNextBid;
    private UUID highestBidderId;
    private Instant startTime;
    private Instant endTime;
    private int bidCount;
    private boolean reserveMet;
    private String imageUrl;
    private List<String> imageUrls = new ArrayList<>();
    private Instant requestedStartTime;
    private Instant requestedEndTime;
    private UUID reviewedById;
    private String reviewedByName;
    private Instant reviewedAt;
    private String reviewNotes;

    public AuctionDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getListingId() {
        return listingId;
    }

    public void setListingId(UUID listingId) {
        this.listingId = listingId;
    }

    public String getListingTitle() {
        return listingTitle;
    }

    public void setListingTitle(String listingTitle) {
        this.listingTitle = listingTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMakeName() {
        return makeName;
    }

    public void setMakeName(String makeName) {
        this.makeName = makeName;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getMileage() {
        return mileage;
    }

    public void setMileage(Integer mileage) {
        this.mileage = mileage;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public void setFuelType(FuelType fuelType) {
        this.fuelType = fuelType;
    }

    public TransmissionType getTransmission() {
        return transmission;
    }

    public void setTransmission(TransmissionType transmission) {
        this.transmission = transmission;
    }

    public BodyType getBodyType() {
        return bodyType;
    }

    public void setBodyType(BodyType bodyType) {
        this.bodyType = bodyType;
    }

    public String getColour() {
        return colour;
    }

    public void setColour(String colour) {
        this.colour = colour;
    }

    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
    }

    public Integer getSeats() {
        return seats;
    }

    public void setSeats(Integer seats) {
        this.seats = seats;
    }

    public Integer getPreviousOwners() {
        return previousOwners;
    }

    public void setPreviousOwners(Integer previousOwners) {
        this.previousOwners = previousOwners;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public UUID getSellerId() {
        return sellerId;
    }

    public void setSellerId(UUID sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public AuctionStatus getStatus() {
        return status;
    }

    public void setStatus(AuctionStatus status) {
        this.status = status;
    }

    public BigDecimal getStartingBid() {
        return startingBid;
    }

    public void setStartingBid(BigDecimal startingBid) {
        this.startingBid = startingBid;
    }

    public BigDecimal getReservePrice() {
        return reservePrice;
    }

    public void setReservePrice(BigDecimal reservePrice) {
        this.reservePrice = reservePrice;
    }

    public BigDecimal getCurrentHighestBid() {
        return currentHighestBid;
    }

    public void setCurrentHighestBid(BigDecimal currentHighestBid) {
        this.currentHighestBid = currentHighestBid;
    }

    public BigDecimal getBidIncrement() {
        return bidIncrement;
    }

    public void setBidIncrement(BigDecimal bidIncrement) {
        this.bidIncrement = bidIncrement;
    }

    public BigDecimal getMinimumNextBid() {
        return minimumNextBid;
    }

    public void setMinimumNextBid(BigDecimal minimumNextBid) {
        this.minimumNextBid = minimumNextBid;
    }

    public UUID getHighestBidderId() {
        return highestBidderId;
    }

    public void setHighestBidderId(UUID highestBidderId) {
        this.highestBidderId = highestBidderId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public int getBidCount() {
        return bidCount;
    }

    public void setBidCount(int bidCount) {
        this.bidCount = bidCount;
    }

    public boolean isReserveMet() {
        return reserveMet;
    }

    public void setReserveMet(boolean reserveMet) {
        this.reserveMet = reserveMet;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls != null ? new ArrayList<>(imageUrls) : new ArrayList<>();
    }

    public Instant getRequestedStartTime() {
        return requestedStartTime;
    }

    public void setRequestedStartTime(Instant requestedStartTime) {
        this.requestedStartTime = requestedStartTime;
    }

    public Instant getRequestedEndTime() {
        return requestedEndTime;
    }

    public void setRequestedEndTime(Instant requestedEndTime) {
        this.requestedEndTime = requestedEndTime;
    }

    public UUID getReviewedById() {
        return reviewedById;
    }

    public void setReviewedById(UUID reviewedById) {
        this.reviewedById = reviewedById;
    }

    public String getReviewedByName() {
        return reviewedByName;
    }

    public void setReviewedByName(String reviewedByName) {
        this.reviewedByName = reviewedByName;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getReviewNotes() {
        return reviewNotes;
    }

    public void setReviewNotes(String reviewNotes) {
        this.reviewNotes = reviewNotes;
    }
}
