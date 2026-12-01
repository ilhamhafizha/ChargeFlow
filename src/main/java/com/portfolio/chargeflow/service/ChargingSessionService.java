package com.portfolio.chargeflow.service;

import com.portfolio.chargeflow.dto.ChargingSessionResponse;
import com.portfolio.chargeflow.dto.CreateChargingSessionRequest;
import com.portfolio.chargeflow.entity.Charger;
import com.portfolio.chargeflow.entity.ChargingSession;
import com.portfolio.chargeflow.repository.ChargerRepository;
import com.portfolio.chargeflow.repository.ChargingSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.temporal.ChronoUnit;

@Service
public class ChargingSessionService {

    private final ChargerRepository chargerRepository;
    private final ChargingSessionRepository sessionRepository;

    public ChargingSessionService(ChargerRepository chargerRepository, ChargingSessionRepository sessionRepository) {
        this.chargerRepository = chargerRepository;
        this.sessionRepository = sessionRepository;
    }

    @Transactional
    public ChargingSessionResponse createSession(CreateChargingSessionRequest request) {
        Charger charger = chargerRepository.findById(request.chargerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Charger not found"));

        if (!charger.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Charger is inactive");
        }

        ChargingSession session = sessionRepository.save(new ChargingSession(
                charger,
                request.startedAt().truncatedTo(ChronoUnit.MICROS),
                request.endedAt().truncatedTo(ChronoUnit.MICROS),
                request.energyKwh()
        ));

        return new ChargingSessionResponse(
                session.getId(), session.getCharger().getId(), session.getStartedAt(),
                session.getEndedAt(), session.getEnergyKwh()
        );
    }
}
