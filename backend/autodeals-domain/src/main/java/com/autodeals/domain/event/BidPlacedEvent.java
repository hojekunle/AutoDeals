package com.autodeals.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public final class BidPlacedEvent extends DomainEvent {
    private final UUID auctionId;
    private final UUID bidId;
    private final UUID bidderId;
    private final BigDecimal amount;

    public BidPlacedEvent(UUID auctionId, UUID bidId, UUID bidderId, BigDecimal amount) {
        this.auctionId = auctionId;
        this.bidId = bidId;
        this.bidderId = bidderId;
        this.amount = amount;
    }

    public UUID auctionId() {
        return auctionId;
    }

    public UUID bidId() {
        return bidId;
    }

    public UUID bidderId() {
        return bidderId;
    }

    public BigDecimal amount() {
        return amount;
    }
}
