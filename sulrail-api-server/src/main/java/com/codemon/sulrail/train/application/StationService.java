package com.codemon.sulrail.train.application;

import com.codemon.sulrail.train.persistence.StationRepository;
import com.codemon.sulrail.train.presentation.response.AllStationResponse;
import com.codemon.sulrail.train.presentation.response.StationResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class StationService {
    private final StationRepository stationRepository;

    public AllStationResponse getAllStations() {
        List<StationResponse> stations = stationRepository.findAll()
                .stream()
                .map(station -> new StationResponse(
                        station.getName(),
                        station.getRegion().getCode()
                ))
                .toList();
        return new AllStationResponse(true, stations);
    }
}
