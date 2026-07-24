package com.autodeals.application.service;

import com.autodeals.application.command.PlaceBidCommand;
import com.autodeals.application.dto.AuctionDto;
import com.autodeals.application.dto.BidDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AuctionService {

    /**
     * Seller submits an auction with a proposed go-live window.
     * Starts in PENDING_REVIEW until a reviewer approves it.
     */
    AuctionDto createAuction(UUID listingId, UUID sellerId, BigDecimal startingBid,
                             BigDecimal reservePrice, BigDecimal bidIncrement,
                             Instant startTime, Instant endTime);

    AuctionDto getById(UUID auctionId);

    AuctionDto getByListingId(UUID listingId);

    List<AuctionDto> findLiveAuctions();

    /** Approved auctions waiting for their go-live window. */
    List<AuctionDto> findUpcomingAuctions();

    /** Submitted auctions awaiting reviewer decision. */
    List<AuctionDto> findPendingReview();

    AuctionDto approveAuction(UUID auctionId, UUID reviewerId,
                              Instant confirmedStart, Instant confirmedEnd, String notes);

    AuctionDto rejectAuction(UUID auctionId, UUID reviewerId, String reason);

    BidDto placeBid(PlaceBidCommand command);

    List<BidDto> getBids(UUID auctionId);

    List<BidDto> findBidsByBidder(UUID bidderId);

    AuctionDto cancelAuction(UUID auctionId, UUID requesterId);

    /** Admin: move ENDED/SETTLED/CANCELLED auction back to SCHEDULED (upcoming). */
    AuctionDto requeueToUpcoming(UUID auctionId, UUID adminId, Instant newStart, Instant newEnd);

    List<AuctionDto> findCompletedAuctions();

    void processEndedAuctions();

    /** Promote SCHEDULED auctions whose startTime has arrived to LIVE. */
    void processScheduledGoLive();
}
