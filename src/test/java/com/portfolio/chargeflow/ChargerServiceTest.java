package com.portfolio.chargeflow;

import com.portfolio.chargeflow.dto.ChargerGroupResponse;
import com.portfolio.chargeflow.dto.ChargerResponse;
import com.portfolio.chargeflow.entity.Charger;
import com.portfolio.chargeflow.entity.Station;
import com.portfolio.chargeflow.repository.ChargerRepository;
import com.portfolio.chargeflow.service.ChargerService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChargerServiceTest {

    private final ChargerRepository repository = mock(ChargerRepository.class);
    private final ChargerService service = new ChargerService(repository);

    @Test
    void groupsActiveChargersByStationIdAndSortsChargersByCode() {
        Station firstStation = station(1L);
        Station secondStation = station(2L);
        List<Charger> chargers = List.of(
                charger(3L, "CH-03", false, firstStation),
                charger(4L, "AA-01", true, secondStation),
                charger(1L, "CH-02", true, firstStation),
                charger(2L, "CH-01", true, firstStation)
        );
        when(repository.findAll()).thenReturn(chargers);

        assertThat(service.listActiveChargersByStation()).containsExactly(
                new ChargerGroupResponse(1L, List.of(
                        new ChargerResponse(2L, "CH-01"),
                        new ChargerResponse(1L, "CH-02")
                )),
                new ChargerGroupResponse(2L, List.of(new ChargerResponse(4L, "AA-01")))
        );
    }

    @Test
    void returnsEmptyListWhenNoChargersAreActive() {
        Charger inactiveCharger = charger(1L, "CH-01", false, station(1L));
        when(repository.findAll()).thenReturn(List.of(inactiveCharger));

        assertThat(service.listActiveChargersByStation()).isEmpty();
    }

    private Station station(Long id) {
        Station station = mock(Station.class);
        when(station.getId()).thenReturn(id);
        return station;
    }

    private Charger charger(Long id, String code, boolean active, Station station) {
        Charger charger = mock(Charger.class);
        when(charger.getId()).thenReturn(id);
        when(charger.getCode()).thenReturn(code);
        when(charger.isActive()).thenReturn(active);
        when(charger.getStation()).thenReturn(station);
        return charger;
    }
}
