package com.portfolio.chargeflow.repository;

import com.portfolio.chargeflow.entity.Charger;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChargerRepository extends JpaRepository<Charger, Long> {

    @Override
    @EntityGraph(attributePaths = "station")
    List<Charger> findAll();
}
