package com.autodeals.infrastructure.pubsub;

import com.autodeals.domain.event.BidPlacedEvent;

public interface AuctionEventPublisher {

    void publishBidPlaced(BidPlacedEvent event);
}
