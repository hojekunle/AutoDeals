package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.AuctionRepository;
import com.autodeals.domain.entity.Auction;
import com.autodeals.domain.enums.AuctionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class AuctionRepositoryAdapter implements AuctionRepository {

    private final JpaAuctionRepository jpa;

    public AuctionRepositoryAdapter(JpaAuctionRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Auction save(Auction auction) {
        return jpa.save(auction);
    }

    @Override
    public Optional<Auction> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<Auction> findByListingId(UUID listingId) {
        return jpa.findByListingId(listingId);
    }

    @Override
    public List<Auction> findByStatus(AuctionStatus status) {
        return jpa.findByStatus(status);
    }

    @Override
    public List<Auction> findBySellerId(UUID sellerId) {
        return jpa.findBySellerId(sellerId);
    }

    @Override
    public List<Auction> findEndingBefore(Instant cutoff) {
        return jpa.findEndingBefore(cutoff);
    }

    @Override
    public List<Auction> findLiveAuctions() {
        return jpa.findLiveAuctions();
    }

    @Override
    public List<Auction> findUpcomingAuctions() {
        return jpa.findUpcomingAuctions();
    }

    @Override
    public List<Auction> findPendingReview() {
        return jpa.findPendingReview();
    }

    @Override
    public List<Auction> findReadyToGoLive(Instant now) {
        return jpa.findReadyToGoLive(now);
    }

    @Override
    public List<Auction> findCompletedAuctions() {
        return jpa.findCompletedAuctions();
    }

    @Override
    public void delete(Auction auction) {
        jpa.delete(auction);
    }
}
