package com.autodeals.application.command;

import java.math.BigDecimal;
import java.util.UUID;

public final class PlaceBidCommand {

    private final UUID auctionId;
    private final UUID bidderId;
    private final BigDecimal amount;

    public PlaceBidCommand(UUID auctionId, UUID bidderId, BigDecimal amount) {
        if (auctionId == null) {
            throw new IllegalArgumentException("auctionId is required");
        }
        if (bidderId == null) {
            throw new IllegalArgumentException("bidderId is required");
        }
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
        this.auctionId = auctionId;
        this.bidderId = bidderId;
        this.amount = amount;
    }

    public UUID auctionId() {
        return auctionId;
    }

    public UUID bidderId() {
        return bidderId;
    }

    public BigDecimal amount() {
        return amount;
    }
}
