package com.autodeals.application.port;

import com.autodeals.domain.entity.Order;
import com.autodeals.domain.enums.OrderStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID id);

    Optional<Order> findByReceiptNumber(String receiptNumber);

    Optional<Order> findByStripePaymentIntentId(String paymentIntentId);

    List<Order> findByBuyerId(UUID buyerId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findPaidBetween(Instant from, Instant to);

    long countByStatus(OrderStatus status);
}
