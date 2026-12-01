package com.portfolio.chargeflow.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ChargingSessionResponse(
        Long id, Long chargerId, Instant startedAt, Instant endedAt, BigDecimal energyKwh
) {
}
