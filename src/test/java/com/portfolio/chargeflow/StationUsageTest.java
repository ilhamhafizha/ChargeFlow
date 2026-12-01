package com.portfolio.chargeflow;

import com.portfolio.chargeflow.controller.StationController;
import com.portfolio.chargeflow.repository.StationRepository;
import com.portfolio.chargeflow.repository.StationUsageProjection;
import com.portfolio.chargeflow.service.StationReportService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StationUsageTest {

    private final StationRepository repository = mock(StationRepository.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(
            new StationController(new StationReportService(repository))
    ).build();

    @Test
    void returnsUsageIncludingStationsWithNoSessions() throws Exception {
        StationUsageProjection central = usage(1L, "Central Hub", 2L, "17.50");
        StationUsageProjection north = usage(3L, "North Hub", 0L, "0.00");
        when(repository.findStationUsage()).thenReturn(List.of(central, north));

        mvc.perform(get("/api/stations/usage"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"stationId":1,"stationName":"Central Hub","sessionCount":2,"totalEnergyKwh":17.50},
                          {"stationId":3,"stationName":"North Hub","sessionCount":0,"totalEnergyKwh":0.00}
                        ]
                        """));
    }

    @Test
    void returnsEmptyArrayWhenThereAreNoStations() throws Exception {
        when(repository.findStationUsage()).thenReturn(List.of());

        mvc.perform(get("/api/stations/usage"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    private StationUsageProjection usage(Long id, String name, Long count, String energy) {
        StationUsageProjection usage = mock(StationUsageProjection.class);
        when(usage.getStationId()).thenReturn(id);
        when(usage.getStationName()).thenReturn(name);
        when(usage.getSessionCount()).thenReturn(count);
        when(usage.getTotalEnergyKwh()).thenReturn(new BigDecimal(energy));
        return usage;
    }
}
