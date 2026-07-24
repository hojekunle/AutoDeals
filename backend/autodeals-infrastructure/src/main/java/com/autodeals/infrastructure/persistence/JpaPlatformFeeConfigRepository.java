package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.PlatformFeeConfig;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaPlatformFeeConfigRepository extends JpaRepository<PlatformFeeConfig, UUID> {

    Optional<PlatformFeeConfig> findFirstByActiveTrueOrderByUpdatedAtDesc();
}
