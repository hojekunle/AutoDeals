package com.autodeals.application.port;

import com.autodeals.domain.entity.Dispute;
import com.autodeals.domain.enums.DisputeStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisputeRepository {

    Dispute save(Dispute dispute);

    Optional<Dispute> findById(UUID id);

    List<Dispute> findByOrderId(UUID orderId);

    List<Dispute> findByStatus(DisputeStatus status);

    List<Dispute> findByRaisedById(UUID userId);

    long countByStatus(DisputeStatus status);
}
