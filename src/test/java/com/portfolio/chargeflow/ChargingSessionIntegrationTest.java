package com.portfolio.chargeflow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class ChargingSessionIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private WebApplicationContext context;

    @Test
    void savedSessionAppearsInStationUsage() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        Long stationId = jdbc.queryForObject(
                "INSERT INTO stations (name) VALUES (?) RETURNING id",
                Long.class, "Charging session integration test"
        );
        Long chargerId = jdbc.queryForObject(
                "INSERT INTO chargers (station_id, code, active) VALUES (?, ?, true) RETURNING id",
                Long.class, stationId, "IT-" + UUID.randomUUID().toString().substring(0, 24)
        );
        String station = "$[?(@.stationId == %d)]".formatted(stationId);

        mvc.perform(get("/api/stations/usage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(station + ".sessionCount").value(contains(0)))
                .andExpect(jsonPath(station + ".totalEnergyKwh").value(contains(0.0)));

        mvc.perform(post("/api/charging-sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chargerId": %d,
                                  "startedAt": "2026-12-01T03:00:00Z",
                                  "endedAt": "2026-12-01T03:30:00Z",
                                  "energyKwh": 7.25
                                }
                                """.formatted(chargerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM charging_sessions WHERE charger_id = ?", Long.class, chargerId
        )).isEqualTo(1L);

        mvc.perform(get("/api/stations/usage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(station + ".sessionCount").value(contains(1)))
                .andExpect(jsonPath(station + ".totalEnergyKwh").value(contains(7.25)));
    }
}
