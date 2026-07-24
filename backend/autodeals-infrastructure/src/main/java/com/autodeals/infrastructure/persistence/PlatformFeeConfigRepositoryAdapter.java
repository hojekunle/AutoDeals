package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.PlatformFeeConfigRepository;
import com.autodeals.domain.entity.PlatformFeeConfig;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class PlatformFeeConfigRepositoryAdapter implements PlatformFeeConfigRepository {

    private final JpaPlatformFeeConfigRepository jpa;

    public PlatformFeeConfigRepositoryAdapter(JpaPlatformFeeConfigRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public PlatformFeeConfig save(PlatformFeeConfig config) {
        return jpa.save(config);
    }

    @Override
    public Optional<PlatformFeeConfig> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<PlatformFeeConfig> findActive() {
        return jpa.findFirstByActiveTrueOrderByUpdatedAtDesc();
    }

    @Override
    public List<PlatformFeeConfig> findAll() {
        return jpa.findAll();
    }

    @Override
    public void delete(PlatformFeeConfig config) {
        jpa.delete(config);
    }
}
