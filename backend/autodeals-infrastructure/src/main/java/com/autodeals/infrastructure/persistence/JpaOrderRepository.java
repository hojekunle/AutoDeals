package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.Order;
import com.autodeals.domain.enums.OrderStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaOrderRepository extends JpaRepository<Order, UUID> {

    Optional<Order> findByReceiptNumber(String receiptNumber);

    Optional<Order> findByStripePaymentIntentId(String paymentIntentId);

    List<Order> findByBuyerIdOrderByCreatedAtDesc(UUID buyerId);

    List<Order> findByStatus(OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.status = com.autodeals.domain.enums.OrderStatus.PAID "
            + "AND o.paidAt >= :from AND o.paidAt < :to")
    List<Order> findPaidBetween(@Param("from") Instant from, @Param("to") Instant to);

    long countByStatus(OrderStatus status);
}
