package com.autodeals.domain.entity;

import com.autodeals.domain.enums.AuctionStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "auctions", indexes = {
        @Index(name = "idx_auction_status", columnList = "status"),
        @Index(name = "idx_auction_end_time", columnList = "endTime")
})
public class Auction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false, unique = true)
    private VehicleListing listing;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AuctionStatus status = AuctionStatus.SCHEDULED;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal startingBid;

    @Column(precision = 12, scale = 2)
    private BigDecimal reservePrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal currentHighestBid;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal bidIncrement;

    private UUID highestBidderId;

    @Column(nullable = false)
    private Instant startTime;

    @Column(nullable = false)
    private Instant endTime;

    @Column(nullable = false)
    private int bidCount = 0;

    /** Seller-proposed go-live window (may match start/end until reviewer adjusts). */
    @Column(nullable = false)
    private Instant requestedStartTime;

    @Column(nullable = false)
    private Instant requestedEndTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private User reviewedBy;

    private Instant reviewedAt;

    @Column(length = 2000)
    private String reviewNotes;

    @OneToMany(mappedBy = "auction", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("placedAt DESC")
    private List<Bid> bids = new ArrayList<>();

    protected Auction() {
    }

    public Auction(VehicleListing listing, User seller, BigDecimal startingBid,
                   BigDecimal reservePrice, BigDecimal bidIncrement,
                   Instant startTime, Instant endTime) {
        if (startingBid == null || startingBid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Starting bid must be positive");
        }
        if (bidIncrement == null || bidIncrement.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Bid increment must be positive");
        }
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        this.listing = listing;
        this.seller = seller;
        this.startingBid = startingBid;
        this.reservePrice = reservePrice;
        this.bidIncrement = bidIncrement;
        this.startTime = startTime;
        this.endTime = endTime;
        this.requestedStartTime = startTime;
        this.requestedEndTime = endTime;
        this.currentHighestBid = null;
        this.status = AuctionStatus.PENDING_REVIEW;
    }

    /**
     * Validates and records a bid. Returns the created Bid.
     * Throws IllegalStateException / IllegalArgumentException on rejection.
     */
    public Bid placeBid(User bidder, BigDecimal amount) {
        Instant now = Instant.now();
        ensureLive(now);

        if (bidder == null) {
            throw new IllegalArgumentException("Bidder is required");
        }
        if (seller != null && seller.getId() != null && seller.getId().equals(bidder.getId())) {
            throw new IllegalArgumentException("Seller cannot bid on their own auction");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Bid amount must be positive");
        }

        BigDecimal minimumRequired = minimumNextBid();
        if (amount.compareTo(minimumRequired) < 0) {
            throw new IllegalArgumentException(
                    "Bid must be at least " + minimumRequired + " (current + increment)");
        }

        for (Bid existing : bids) {
            existing.setWinning(false);
        }

        Bid bid = new Bid(this, bidder, amount);
        bid.setWinning(true);
        bids.add(bid);

        this.currentHighestBid = amount;
        this.highestBidderId = bidder.getId();
        this.bidCount++;

        return bid;
    }

    public BigDecimal minimumNextBid() {
        if (currentHighestBid == null) {
            return startingBid;
        }
        return currentHighestBid.add(bidIncrement);
    }

    public boolean isReserveMet() {
        if (reservePrice == null) {
            return currentHighestBid != null;
        }
        return currentHighestBid != null && currentHighestBid.compareTo(reservePrice) >= 0;
    }

    public void submitForReview() {
        this.status = AuctionStatus.PENDING_REVIEW;
    }

    public void approve(User reviewer, Instant confirmedStart, Instant confirmedEnd, String notes) {
        if (status != AuctionStatus.PENDING_REVIEW) {
            throw new IllegalStateException("Only pending auctions can be approved");
        }
        if (reviewer == null) {
            throw new IllegalArgumentException("Reviewer is required");
        }
        Instant start = confirmedStart != null ? confirmedStart : requestedStartTime;
        Instant end = confirmedEnd != null ? confirmedEnd : requestedEndTime;
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Approved end time must be after start time");
        }
        this.startTime = start;
        this.endTime = end;
        this.reviewedBy = reviewer;
        this.reviewedAt = Instant.now();
        this.reviewNotes = notes;
        this.status = AuctionStatus.SCHEDULED;
    }

    public void reject(User reviewer, String reason) {
        if (status != AuctionStatus.PENDING_REVIEW) {
            throw new IllegalStateException("Only pending auctions can be rejected");
        }
        if (reviewer == null) {
            throw new IllegalArgumentException("Reviewer is required");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason is required");
        }
        this.reviewedBy = reviewer;
        this.reviewedAt = Instant.now();
        this.reviewNotes = reason;
        this.status = AuctionStatus.REJECTED;
    }

    public void goLive() {
        if (status != AuctionStatus.SCHEDULED) {
            throw new IllegalStateException("Only scheduled (approved) auctions can go live");
        }
        this.status = AuctionStatus.LIVE;
    }

    /** Seed/admin helper to force a live auction without review. */
    public void forceLiveForSeed() {
        this.status = AuctionStatus.LIVE;
    }

    public void end() {
        if (status != AuctionStatus.LIVE && status != AuctionStatus.SCHEDULED) {
            throw new IllegalStateException("Auction cannot be ended from status " + status);
        }
        this.status = AuctionStatus.ENDED;
    }

    public void cancel() {
        if (status == AuctionStatus.SETTLED || status == AuctionStatus.ENDED) {
            throw new IllegalStateException("Cannot cancel a settled or ended auction");
        }
        this.status = AuctionStatus.CANCELLED;
    }

    public void settle() {
        if (status != AuctionStatus.ENDED) {
            throw new IllegalStateException("Only ended auctions can be settled");
        }
        this.status = AuctionStatus.SETTLED;
    }

    /**
     * Admin-only: move a completed auction back to upcoming with a fresh go-live window.
     * Clears prior bids so the lot can run again.
     */
    public void requeueToUpcoming(Instant newStart, Instant newEnd) {
        if (status != AuctionStatus.ENDED && status != AuctionStatus.SETTLED && status != AuctionStatus.CANCELLED) {
            throw new IllegalStateException("Only completed auctions can be moved back to upcoming");
        }
        if (newStart == null || newEnd == null || !newEnd.isAfter(newStart)) {
            throw new IllegalArgumentException("New end time must be after start time");
        }
        this.bids.clear();
        this.currentHighestBid = null;
        this.highestBidderId = null;
        this.bidCount = 0;
        this.startTime = newStart;
        this.endTime = newEnd;
        this.requestedStartTime = newStart;
        this.requestedEndTime = newEnd;
        this.reviewNotes = "Requeued to upcoming by admin";
        this.status = AuctionStatus.SCHEDULED;
    }

    public boolean hasEnded(Instant now) {
        return now.isAfter(endTime) || now.equals(endTime);
    }

    public boolean isLive(Instant now) {
        return status == AuctionStatus.LIVE
                && !now.isBefore(startTime)
                && now.isBefore(endTime);
    }

    private void ensureLive(Instant now) {
        if (status == AuctionStatus.SCHEDULED && !now.isBefore(startTime) && now.isBefore(endTime)) {
            this.status = AuctionStatus.LIVE;
        }
        if (status != AuctionStatus.LIVE) {
            throw new IllegalStateException("Auction is not live (status=" + status + ")");
        }
        if (now.isBefore(startTime)) {
            throw new IllegalStateException("Auction has not started yet");
        }
        if (!now.isBefore(endTime)) {
            this.status = AuctionStatus.ENDED;
            throw new IllegalStateException("Auction has ended");
        }
    }

    public UUID getId() {
        return id;
    }

    public VehicleListing getListing() {
        return listing;
    }

    public User getSeller() {
        return seller;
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

    public BigDecimal getReservePrice() {
        return reservePrice;
    }

    public BigDecimal getCurrentHighestBid() {
        return currentHighestBid;
    }

    public BigDecimal getBidIncrement() {
        return bidIncrement;
    }

    public UUID getHighestBidderId() {
        return highestBidderId;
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

    public void extendEndTime(Instant newEndTime) {
        if (newEndTime == null || !newEndTime.isAfter(this.endTime)) {
            throw new IllegalArgumentException("New end time must be after current end time");
        }
        this.endTime = newEndTime;
    }

    public int getBidCount() {
        return bidCount;
    }

    public List<Bid> getBids() {
        return bids;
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

    public User getReviewedBy() {
        return reviewedBy;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public String getReviewNotes() {
        return reviewNotes;
    }
}
