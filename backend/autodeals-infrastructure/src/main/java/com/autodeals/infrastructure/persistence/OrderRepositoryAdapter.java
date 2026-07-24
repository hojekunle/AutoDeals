package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.OrderRepository;
import com.autodeals.domain.entity.Order;
import com.autodeals.domain.enums.OrderStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class OrderRepositoryAdapter implements OrderRepository {

    private final JpaOrderRepository jpa;

    public OrderRepositoryAdapter(JpaOrderRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Order save(Order order) {
        return jpa.save(order);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<Order> findByReceiptNumber(String receiptNumber) {
        return jpa.findByReceiptNumber(receiptNumber);
    }

    @Override
    public Optional<Order> findByStripePaymentIntentId(String paymentIntentId) {
        return jpa.findByStripePaymentIntentId(paymentIntentId);
    }

    @Override
    public List<Order> findByBuyerId(UUID buyerId) {
        return jpa.findByBuyerIdOrderByCreatedAtDesc(buyerId);
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return jpa.findByStatus(status);
    }

    @Override
    public List<Order> findPaidBetween(Instant from, Instant to) {
        return jpa.findPaidBetween(from, to);
    }

    @Override
    public long countByStatus(OrderStatus status) {
        return jpa.countByStatus(status);
    }
}
