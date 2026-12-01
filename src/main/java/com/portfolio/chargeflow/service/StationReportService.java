package com.portfolio.chargeflow.service;

import com.portfolio.chargeflow.dto.StationUsageResponse;
import com.portfolio.chargeflow.repository.StationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StationReportService {

    private final StationRepository stationRepository;

    public StationReportService(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    public List<StationUsageResponse> listStationUsage() {
        return stationRepository.findStationUsage().stream()
                .map(usage -> new StationUsageResponse(
                        usage.getStationId(), usage.getStationName(),
                        usage.getSessionCount(), usage.getTotalEnergyKwh()
                ))
                .toList();
    }
}
