package com.autodeals.domain.enums;

public enum OrderStatus {
    /** Buyer must pay the escrow deposit. */
    PENDING_DEPOSIT,
    /** Deposit held in escrow; listing reserved pending meetup / remainder. */
    DEPOSIT_PAID,
    /** Remainder paid; parties notified for handover. */
    COMPLETED,
    CANCELLED,
    REFUNDED,
    DISPUTED,
    /** Legacy aliases kept for existing rows. */
    PENDING_PAYMENT,
    PAID,
    PROCESSING
}
