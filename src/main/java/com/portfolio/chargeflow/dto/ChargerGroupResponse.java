package com.portfolio.chargeflow.dto;

import java.util.List;

public record ChargerGroupResponse(Long stationId, List<ChargerResponse> chargers) {
}
