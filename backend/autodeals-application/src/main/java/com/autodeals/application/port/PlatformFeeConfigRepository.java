package com.autodeals.application.port;

import com.autodeals.domain.entity.PlatformFeeConfig;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlatformFeeConfigRepository {

    PlatformFeeConfig save(PlatformFeeConfig config);

    Optional<PlatformFeeConfig> findById(UUID id);

    Optional<PlatformFeeConfig> findActive();

    List<PlatformFeeConfig> findAll();

    void delete(PlatformFeeConfig config);
}
