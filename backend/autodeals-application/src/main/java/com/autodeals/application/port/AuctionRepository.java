package com.autodeals.application.port;

import com.autodeals.domain.entity.Auction;
import com.autodeals.domain.enums.AuctionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuctionRepository {

    Auction save(Auction auction);

    Optional<Auction> findById(UUID id);

    Optional<Auction> findByListingId(UUID listingId);

    List<Auction> findByStatus(AuctionStatus status);

    List<Auction> findBySellerId(UUID sellerId);

    List<Auction> findEndingBefore(Instant cutoff);

    List<Auction> findLiveAuctions();

    List<Auction> findUpcomingAuctions();

    List<Auction> findPendingReview();

    List<Auction> findReadyToGoLive(Instant now);

    List<Auction> findCompletedAuctions();

    void delete(Auction auction);
}
