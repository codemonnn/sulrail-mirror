package com.codemon.sulrail.train.application;

import com.codemon.sulrail.train.application.result.AllStationResult;
import com.codemon.sulrail.train.domain.Station;
import com.codemon.sulrail.train.persistence.StationRepository;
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
        List<Station> stations = stationRepository.findAll();


        List< AllStationResult.StationResult> stationResults = stations
                .stream()
                .map(AllStationResult.StationResult::from)
                .toList();

        return new AllStationResult(stationResults);
    }
}