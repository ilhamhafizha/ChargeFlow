package com.portfolio.chargeflow;

import com.portfolio.chargeflow.controller.ChargingSessionController;
import com.portfolio.chargeflow.entity.Charger;
import com.portfolio.chargeflow.entity.ChargingSession;
import com.portfolio.chargeflow.repository.ChargerRepository;
import com.portfolio.chargeflow.repository.ChargingSessionRepository;
import com.portfolio.chargeflow.service.ChargingSessionService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChargingSessionTest {

    private static final String VALID_REQUEST = """
            {"chargerId":1,"startedAt":"2026-12-01T03:00:00Z","endedAt":"2026-12-01T03:30:00Z","energyKwh":7.25}
            """;

    private final ChargerRepository chargers = mock(ChargerRepository.class);
    private final ChargingSessionRepository sessions = mock(ChargingSessionRepository.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(
            new ChargingSessionController(new ChargingSessionService(chargers, sessions))
    ).build();

    @Test
    void createsSessionForActiveCharger() throws Exception {
        Charger charger = mock(Charger.class);
        when(charger.getId()).thenReturn(1L);
        when(charger.isActive()).thenReturn(true);
        when(chargers.findById(1L)).thenReturn(Optional.of(charger));
        when(sessions.save(any(ChargingSession.class))).thenAnswer(invocation -> {
            ChargingSession saved = org.mockito.Mockito.spy(invocation.getArgument(0, ChargingSession.class));
            org.mockito.Mockito.doReturn(42L).when(saved).getId();
            return saved;
        });

        submit(VALID_REQUEST)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.chargerId").value(1))
                .andExpect(jsonPath("$.energyKwh").value(7.25));

        ArgumentCaptor<ChargingSession> session = ArgumentCaptor.forClass(ChargingSession.class);
        verify(sessions).save(session.capture());
        assertThat(session.getValue().getCharger()).isSameAs(charger);
        assertThat(session.getValue().getStartedAt()).isEqualTo(Instant.parse("2026-12-01T03:00:00Z"));
        assertThat(session.getValue().getEndedAt()).isEqualTo(Instant.parse("2026-12-01T03:30:00Z"));
        assertThat(session.getValue().getEnergyKwh()).isEqualByComparingTo("7.25");
    }

    @Test
    void rejectsInvalidInputBeforeAccessingRepositories() throws Exception {
        submit("{").andExpect(status().isBadRequest());
        submit("{}").andExpect(status().isBadRequest());
        submit(VALID_REQUEST.replace("7.25", "0")).andExpect(status().isBadRequest());
        submit(VALID_REQUEST.replace("7.25", "7.251")).andExpect(status().isBadRequest());
        submit(VALID_REQUEST.replace("03:30:00Z", "03:00:00Z")).andExpect(status().isBadRequest());

        verifyNoInteractions(chargers, sessions);
    }

    @Test
    void rejectsUnknownChargerWithoutSaving() throws Exception {
        when(chargers.findById(1L)).thenReturn(Optional.empty());

        submit(VALID_REQUEST).andExpect(status().isNotFound());
        verifyNoInteractions(sessions);
    }

    @Test
    void rejectsInactiveChargerWithoutSaving() throws Exception {
        Charger charger = mock(Charger.class);
        when(charger.isActive()).thenReturn(false);
        when(chargers.findById(1L)).thenReturn(Optional.of(charger));

        submit(VALID_REQUEST).andExpect(status().isConflict());
        verifyNoInteractions(sessions);
    }

    private ResultActions submit(String request) throws Exception {
        return mvc.perform(post("/api/charging-sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request));
    }
}
