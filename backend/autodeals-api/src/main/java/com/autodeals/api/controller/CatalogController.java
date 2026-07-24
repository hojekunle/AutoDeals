package com.autodeals.api.controller;

import com.autodeals.application.port.MakeRepository;
import com.autodeals.domain.entity.Make;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final MakeRepository makeRepository;

    public CatalogController(MakeRepository makeRepository) {
        this.makeRepository = makeRepository;
    }

    @GetMapping("/makes")
    public ResponseEntity<List<MakeDto>> makes() {
        List<MakeDto> result = makeRepository.findAll().stream()
                .map(m -> new MakeDto(m.getId(), m.getName(), m.getLogoUrl(),
                        m.getModels().stream()
                                .map(mod -> new ModelDto(mod.getId(), mod.getName()))
                                .collect(Collectors.toList())))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/makes/{makeId}/models")
    public ResponseEntity<List<ModelDto>> models(@PathVariable UUID makeId) {
        Make make = makeRepository.findById(makeId).orElseThrow();
        List<ModelDto> models = make.getModels().stream()
                .map(m -> new ModelDto(m.getId(), m.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(models);
    }

    public record MakeDto(UUID id, String name, String logoUrl, List<ModelDto> models) {
    }

    public record ModelDto(UUID id, String name) {
    }
}
