package com.portfolio.chargeflow.controller;

import com.portfolio.chargeflow.dto.StationUsageResponse;
import com.portfolio.chargeflow.service.StationReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final StationReportService stationReportService;

    public StationController(StationReportService stationReportService) {
        this.stationReportService = stationReportService;
    }

    @GetMapping("/usage")
    public List<StationUsageResponse> listStationUsage() {
        return stationReportService.listStationUsage();
    }
}
