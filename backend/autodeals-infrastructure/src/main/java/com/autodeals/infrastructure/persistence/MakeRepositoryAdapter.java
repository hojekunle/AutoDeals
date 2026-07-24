package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.MakeRepository;
import com.autodeals.domain.entity.Make;
import com.autodeals.domain.entity.Model;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MakeRepositoryAdapter implements MakeRepository {

    private final JpaMakeRepository jpa;

    public MakeRepositoryAdapter(JpaMakeRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Make save(Make make) {
        return jpa.save(make);
    }

    @Override
    public Optional<Make> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<Make> findByName(String name) {
        return jpa.findByNameIgnoreCase(name);
    }

    @Override
    public List<Make> findAll() {
        return jpa.findAllWithModels();
    }

    @Override
    public Optional<Model> findModelById(UUID modelId) {
        return jpa.findModelById(modelId);
    }

    @Override
    public Optional<Model> findModelByMakeAndName(UUID makeId, String modelName) {
        return jpa.findModelByMakeAndName(makeId, modelName);
    }

    @Override
    public void delete(Make make) {
        jpa.delete(make);
    }
}
