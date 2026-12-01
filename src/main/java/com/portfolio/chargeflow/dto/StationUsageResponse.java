package com.portfolio.chargeflow.dto;

import java.math.BigDecimal;

public record StationUsageResponse(
        Long stationId, String stationName, Long sessionCount, BigDecimal totalEnergyKwh
) {
}
