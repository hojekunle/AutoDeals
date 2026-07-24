package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.DisputeRepository;
import com.autodeals.domain.entity.Dispute;
import com.autodeals.domain.enums.DisputeStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DisputeRepositoryAdapter implements DisputeRepository {

    private final JpaDisputeRepository jpa;

    public DisputeRepositoryAdapter(JpaDisputeRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Dispute save(Dispute dispute) {
        return jpa.save(dispute);
    }

    @Override
    public Optional<Dispute> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public List<Dispute> findByOrderId(UUID orderId) {
        return jpa.findByOrderId(orderId);
    }

    @Override
    public List<Dispute> findByStatus(DisputeStatus status) {
        return jpa.findByStatus(status);
    }

    @Override
    public List<Dispute> findByRaisedById(UUID userId) {
        return jpa.findByRaisedById(userId);
    }

    @Override
    public long countByStatus(DisputeStatus status) {
        return jpa.countByStatus(status);
    }
}
