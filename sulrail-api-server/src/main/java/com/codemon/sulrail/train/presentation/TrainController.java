package com.codemon.sulrail.train.presentation;

import com.codemon.sulrail.train.application.StationService;
import com.codemon.sulrail.train.application.TrainApiClient;
import com.codemon.sulrail.train.application.TrainApiService;
import com.codemon.sulrail.train.application.result.AllStationResult;
import com.codemon.sulrail.train.application.result.TrainRouteResult;
import com.codemon.sulrail.train.presentation.response.AllStationResponse;
import com.codemon.sulrail.train.presentation.response.TrainApiResponse;
import com.codemon.sulrail.train.presentation.response.TrainRouteResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "train")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/train")
public class TrainController {
    private final StationService stationService;
    private final TrainApiClient trainApiClient;
    private final TrainApiService trainApiService;

    @GetMapping("/station")
    public AllStationResponse getAllStations() {
        AllStationResult result = stationService.getAllStations();

        List<AllStationResponse.Station> station = result.stations().stream()
                .map(stationResult -> new AllStationResponse.Station(
                        stationResult.stationCode(),
                        stationResult.stationName(),
                        stationResult.regionCode()
                ))
                .toList();
        return new AllStationResponse(true, station);

    }
    @GetMapping("/route")
    public ResponseEntity<TrainRouteResponse> getTrainRoute(
            @RequestParam(name = "depPlaceCode") String depPlaceId,
            @RequestParam(name = "arrPlaceCode") String arrPlaceId,
            @RequestParam(name = "depDate") String depPlandTime,
            @RequestParam int pageNo
    ) {
        TrainRouteResult result = trainApiService.getTrainRoutes(depPlaceId, arrPlaceId, depPlandTime, pageNo);
        return ResponseEntity.ok(TrainRouteResponse.from(result));
    }


}
