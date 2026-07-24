package com.autodeals.application.port;

import com.autodeals.domain.entity.Make;
import com.autodeals.domain.entity.Model;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MakeRepository {

    Make save(Make make);

    Optional<Make> findById(UUID id);

    Optional<Make> findByName(String name);

    List<Make> findAll();

    Optional<Model> findModelById(UUID modelId);

    Optional<Model> findModelByMakeAndName(UUID makeId, String modelName);

    void delete(Make make);
}
