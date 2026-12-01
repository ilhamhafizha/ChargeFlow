package com.portfolio.chargeflow.controller;

import com.portfolio.chargeflow.dto.ChargerGroupResponse;
import com.portfolio.chargeflow.service.ChargerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chargers")
public class ChargerController {

    private final ChargerService chargerService;

    public ChargerController(ChargerService chargerService) {
        this.chargerService = chargerService;
    }

    @GetMapping("/active")
    public List<ChargerGroupResponse> listActiveChargers() {
        return chargerService.listActiveChargersByStation();
    }
}
