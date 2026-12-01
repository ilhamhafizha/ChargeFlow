package com.portfolio.chargeflow.repository;

import com.portfolio.chargeflow.entity.ChargingSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargingSessionRepository extends JpaRepository<ChargingSession, Long> {
}
