package com.portfolio.chargeflow.controller;

import com.portfolio.chargeflow.dto.ChargingSessionResponse;
import com.portfolio.chargeflow.dto.CreateChargingSessionRequest;
import com.portfolio.chargeflow.service.ChargingSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/charging-sessions")
public class ChargingSessionController {

    private final ChargingSessionService chargingSessionService;

    public ChargingSessionController(ChargingSessionService chargingSessionService) {
        this.chargingSessionService = chargingSessionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChargingSessionResponse createSession(@Valid @RequestBody CreateChargingSessionRequest request) {
        return chargingSessionService.createSession(request);
    }
}
