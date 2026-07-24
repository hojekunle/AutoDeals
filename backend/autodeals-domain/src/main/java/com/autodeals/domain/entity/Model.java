package com.autodeals.domain.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "models", uniqueConstraints = @UniqueConstraint(columnNames = {"make_id", "name"}))
public class Model {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "make_id", nullable = false)
    private Make make;

    protected Model() {
    }

    public Model(String name, Make make) {
        this.name = name;
        this.make = make;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Make getMake() {
        return make;
    }

    void setMake(Make make) {
        this.make = make;
    }
}
