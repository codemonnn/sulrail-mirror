package com.codemon.sulrail.train.application;

import com.codemon.sulrail.train.application.result.AllStationResult;
import com.codemon.sulrail.train.domain.Station;
import com.codemon.sulrail.train.persistence.StationRepository;
import com.codemon.sulrail.train.presentation.response.AllStationResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class StationService {
    private final StationRepository stationRepository;

    public AllStationResult getAllStations() {
        List<AllStationResult.Station> stations = fetchAllStations();
        return new AllStationResult(stations);
    }

    private List<Station> findAllEntities() {
        return stationRepository.findAll();
    }

    private List<AllStationResult.Station> fetchAllStations() {
        return findAllEntities().stream()
                .map(this::mapToStationResult)
                .toList();
    }

    private AllStationResult.Station mapToStationResult(Station station) {
        String regionCode = (station.getRegion() != null) ?  station.getRegion().getCode() : null;
        return new AllStationResult.Station(
                station.getCode(),
                station.getName(),
                regionCode
        );
    }
}