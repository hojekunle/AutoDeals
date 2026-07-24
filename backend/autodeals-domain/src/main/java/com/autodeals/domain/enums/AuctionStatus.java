package com.autodeals.domain.enums;

public enum AuctionStatus {
    /** Seller submitted; awaiting reviewer approval before go-live. */
    PENDING_REVIEW,
    /** Reviewer rejected the proposed auction. */
    REJECTED,
    /** Approved upcoming auction waiting for its go-live window. */
    SCHEDULED,
    LIVE,
    ENDED,
    CANCELLED,
    SETTLED
}
