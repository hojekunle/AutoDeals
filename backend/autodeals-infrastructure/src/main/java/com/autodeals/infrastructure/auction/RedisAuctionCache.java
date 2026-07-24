package com.autodeals.infrastructure.auction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis-backed auction cache.
 * Keys: auction:{id}:highest, auction:{id}:bidder, auction:{id}:count, auction:{id}:end
 */
@Component
@ConditionalOnProperty(prefix = "autodeals.redis", name = "enabled", havingValue = "true")
public class RedisAuctionCache implements AuctionCache {

    private static final String KEY_HIGHEST = "auction:%s:highest";
    private static final String KEY_BIDDER = "auction:%s:bidder";
    private static final String KEY_COUNT = "auction:%s:count";
    private static final String KEY_END = "auction:%s:end";

    private final StringRedisTemplate redis;

    public RedisAuctionCache(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void putHighestBid(UUID auctionId, BigDecimal amount, UUID bidderId, int bidCount, Instant endTime) {
        String id = auctionId.toString();
        Map<String, String> values = new HashMap<>();
        values.put(KEY_HIGHEST.formatted(id), amount.toPlainString());
        values.put(KEY_BIDDER.formatted(id), bidderId != null ? bidderId.toString() : "");
        values.put(KEY_COUNT.formatted(id), String.valueOf(bidCount));
        values.put(KEY_END.formatted(id), endTime != null ? endTime.toString() : "");

        values.forEach((k, v) -> redis.opsForValue().set(k, v, 7, TimeUnit.DAYS));
    }

    @Override
    public Optional<AuctionCacheEntry> get(UUID auctionId) {
        String id = auctionId.toString();
        String highest = redis.opsForValue().get(KEY_HIGHEST.formatted(id));
        if (highest == null) {
            return Optional.empty();
        }
        String bidder = redis.opsForValue().get(KEY_BIDDER.formatted(id));
        String count = redis.opsForValue().get(KEY_COUNT.formatted(id));
        String end = redis.opsForValue().get(KEY_END.formatted(id));

        return Optional.of(new AuctionCacheEntry(
                new BigDecimal(highest),
                bidder != null && !bidder.isBlank() ? UUID.fromString(bidder) : null,
                count != null ? Integer.parseInt(count) : 0,
                end != null && !end.isBlank() ? Instant.parse(end) : null
        ));
    }

    @Override
    public void evict(UUID auctionId) {
        String id = auctionId.toString();
        redis.delete(KEY_HIGHEST.formatted(id));
        redis.delete(KEY_BIDDER.formatted(id));
        redis.delete(KEY_COUNT.formatted(id));
        redis.delete(KEY_END.formatted(id));
    }
}
