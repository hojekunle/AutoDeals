package com.autodeals.domain.event;

import java.util.UUID;

public final class OrderPaidEvent extends DomainEvent {
    private final UUID orderId;
    private final UUID buyerId;
    private final String receiptNumber;

    public OrderPaidEvent(UUID orderId, UUID buyerId, String receiptNumber) {
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.receiptNumber = receiptNumber;
    }

    public UUID orderId() {
        return orderId;
    }

    public UUID buyerId() {
        return buyerId;
    }

    public String receiptNumber() {
        return receiptNumber;
    }
}
