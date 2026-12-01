package com.portfolio.chargeflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record CreateChargingSessionRequest(
        @NotNull @Positive Long chargerId,
        @NotNull Instant startedAt,
        @NotNull Instant endedAt,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal energyKwh
) {

    @AssertTrue(message = "endedAt must be after startedAt at microsecond precision")
    @JsonIgnore
    public boolean isTimeRangeValid() {
        return startedAt == null || endedAt == null
                || endedAt.truncatedTo(ChronoUnit.MICROS).isAfter(startedAt.truncatedTo(ChronoUnit.MICROS));
    }
}
