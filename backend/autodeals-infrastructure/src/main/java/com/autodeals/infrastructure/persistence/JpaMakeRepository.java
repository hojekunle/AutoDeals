package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.Make;
import com.autodeals.domain.entity.Model;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaMakeRepository extends JpaRepository<Make, UUID> {

    Optional<Make> findByNameIgnoreCase(String name);

    @Query("SELECT m FROM Make m LEFT JOIN FETCH m.models ORDER BY m.name")
    List<Make> findAllWithModels();

    @Query("SELECT m FROM Model m WHERE m.id = :id")
    Optional<Model> findModelById(@Param("id") UUID id);

    @Query("SELECT m FROM Model m WHERE m.make.id = :makeId AND LOWER(m.name) = LOWER(:name)")
    Optional<Model> findModelByMakeAndName(@Param("makeId") UUID makeId, @Param("name") String name);
}
