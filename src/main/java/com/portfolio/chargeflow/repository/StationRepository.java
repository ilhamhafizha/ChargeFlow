package com.portfolio.chargeflow.repository;

import com.portfolio.chargeflow.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StationRepository extends JpaRepository<Station, Long> {

    @Query(value = """
            SELECT stations.id AS "stationId",
                   stations.name AS "stationName",
                   COUNT(charging_sessions.id) AS "sessionCount",
                   COALESCE(SUM(charging_sessions.energy_kwh), 0.00) AS "totalEnergyKwh"
            FROM stations
            LEFT JOIN chargers ON chargers.station_id = stations.id
            LEFT JOIN charging_sessions ON charging_sessions.charger_id = chargers.id
            GROUP BY stations.id, stations.name
            ORDER BY stations.id
            """, nativeQuery = true)
    List<StationUsageProjection> findStationUsage();
}
