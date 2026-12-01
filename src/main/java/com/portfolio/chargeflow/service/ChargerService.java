package com.portfolio.chargeflow.service;

import com.portfolio.chargeflow.dto.ChargerGroupResponse;
import com.portfolio.chargeflow.dto.ChargerResponse;
import com.portfolio.chargeflow.entity.Charger;
import com.portfolio.chargeflow.repository.ChargerRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class ChargerService {

    private final ChargerRepository chargerRepository;

    public ChargerService(ChargerRepository chargerRepository) {
        this.chargerRepository = chargerRepository;
    }

    public List<ChargerGroupResponse> listActiveChargersByStation() {
        Map<Long, List<ChargerResponse>> chargersByStation = chargerRepository.findAll().stream()
                .filter(Charger::isActive)
                .sorted(Comparator.comparing(Charger::getCode))
                .collect(Collectors.groupingBy(
                        charger -> charger.getStation().getId(),
                        TreeMap::new,
                        Collectors.mapping(
                                charger -> new ChargerResponse(charger.getId(), charger.getCode()),
                                Collectors.toList()
                        )
                ));

        return chargersByStation.entrySet().stream()
                .map(group -> new ChargerGroupResponse(group.getKey(), group.getValue()))
                .toList();
    }
}
