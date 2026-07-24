package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.Dispute;
import com.autodeals.domain.enums.DisputeStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaDisputeRepository extends JpaRepository<Dispute, UUID> {

    List<Dispute> findByOrderId(UUID orderId);

    List<Dispute> findByStatus(DisputeStatus status);

    List<Dispute> findByRaisedById(UUID userId);

    long countByStatus(DisputeStatus status);
}
