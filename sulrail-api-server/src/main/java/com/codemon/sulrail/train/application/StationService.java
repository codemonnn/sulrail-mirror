package com.codemon.sulrail.train.application;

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

    public AllStationResponse getAllStations() {
        List<AllStationResponse.StationResponse> stations = stationRepository.findAll()
                .stream()
                .map(station -> new AllStationResponse.StationResponse(
                        station.getCode(),
                        station.getName(),
                        station.getRegion().getCode()
                ))
                .toList();
        return new AllStationResponse(true, stations);
    }
}
