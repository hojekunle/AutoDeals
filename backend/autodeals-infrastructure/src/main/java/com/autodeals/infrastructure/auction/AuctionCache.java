package com.autodeals.infrastructure.auction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AuctionCache {

    void putHighestBid(UUID auctionId, BigDecimal amount, UUID bidderId, int bidCount, Instant endTime);

    Optional<AuctionCacheEntry> get(UUID auctionId);

    void evict(UUID auctionId);

    record AuctionCacheEntry(
            BigDecimal highestBid,
            UUID highestBidderId,
            int bidCount,
            Instant endTime
    ) {
    }
}
