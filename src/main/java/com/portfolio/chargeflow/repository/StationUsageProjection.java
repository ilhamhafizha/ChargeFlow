package com.portfolio.chargeflow.repository;

import java.math.BigDecimal;

public interface StationUsageProjection {
    Long getStationId();
    String getStationName();
    Long getSessionCount();
    BigDecimal getTotalEnergyKwh();
}
