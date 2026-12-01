package com.portfolio.chargeflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "chargers")
public class Charger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false)
    private boolean active;

    protected Charger() {
    }

    public Long getId() {
        return id;
    }

    public Station getStation() {
        return station;
    }

    public String getCode() {
        return code;
    }

    public boolean isActive() {
        return active;
    }
}
