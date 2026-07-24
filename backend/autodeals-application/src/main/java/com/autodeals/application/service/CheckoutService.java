package com.autodeals.application.service;

import com.autodeals.application.dto.CheckoutRequest;
import com.autodeals.application.dto.OrderDto;
import com.autodeals.application.dto.ReceiptDto;
import java.util.List;
import java.util.UUID;

public interface CheckoutService {

    OrderDto checkout(UUID buyerId, CheckoutRequest request);

    OrderDto confirmPayment(String stripePaymentIntentId);

    /** Buyer pays remainder after meetup; notifies buyer and seller for handover. */
    OrderDto confirmRemainder(UUID orderId, UUID requesterId);

    OrderDto getOrder(UUID orderId, UUID requesterId);

    List<OrderDto> getOrdersForBuyer(UUID buyerId);

    ReceiptDto getReceipt(String receiptNumber, UUID requesterId);
}
