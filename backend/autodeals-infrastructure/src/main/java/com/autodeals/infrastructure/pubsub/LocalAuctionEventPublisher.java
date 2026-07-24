package com.autodeals.infrastructure.pubsub;

import com.autodeals.domain.event.BidPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * No-op / local fallback when GCP Pub/Sub is disabled (default).
 */
@Component
@ConditionalOnProperty(prefix = "autodeals.gcp.pubsub", name = "enabled", havingValue = "false", matchIfMissing = true)
public class LocalAuctionEventPublisher implements AuctionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LocalAuctionEventPublisher.class);

    @Override
    public void publishBidPlaced(BidPlacedEvent event) {
        log.info("Local pub/sub: BidPlaced auctionId={} bidId={} amount={}",
                event.auctionId(), event.bidId(), event.amount());
    }
}
