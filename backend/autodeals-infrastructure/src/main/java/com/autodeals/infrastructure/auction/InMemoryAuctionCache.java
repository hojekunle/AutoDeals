package com.autodeals.infrastructure.auction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * In-memory fallback when Redis is disabled (local/dev).
 * Activate with autodeals.redis.enabled=false (default).
 */
@Component
@ConditionalOnProperty(prefix = "autodeals.redis", name = "enabled", havingValue = "false", matchIfMissing = true)
public class InMemoryAuctionCache implements AuctionCache {

    private final Map<UUID, AuctionCacheEntry> store = new ConcurrentHashMap<>();

    @Override
    public void putHighestBid(UUID auctionId, BigDecimal amount, UUID bidderId, int bidCount, Instant endTime) {
        store.put(auctionId, new AuctionCacheEntry(amount, bidderId, bidCount, endTime));
    }

    @Override
    public Optional<AuctionCacheEntry> get(UUID auctionId) {
        return Optional.ofNullable(store.get(auctionId));
    }

    @Override
    public void evict(UUID auctionId) {
        store.remove(auctionId);
    }
}
