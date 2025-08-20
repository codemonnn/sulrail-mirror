package com.codemon.sulrail.feature.train.presentation;

import com.codemon.sulrail.feature.train.application.command.GetTrainRoutesCommand;
import com.codemon.sulrail.feature.train.application.command.RecommendTrainCommand;
import com.codemon.sulrail.feature.train.application.result.AllStationResult;
import com.codemon.sulrail.feature.train.application.result.RecommendTrainResult;
import com.codemon.sulrail.feature.train.application.result.TrainRouteResult;
import com.codemon.sulrail.feature.train.presentation.request.GetTrainRouteRequest;
import com.codemon.sulrail.feature.train.presentation.response.AllStationResponse;
import com.codemon.sulrail.feature.train.presentation.response.RecommendTrainResponse;
import com.codemon.sulrail.feature.train.presentation.response.TrainRouteResponse;
import com.codemon.sulrail.feature.train.application.TrainService;
import com.codemon.sulrail.feature.train.application.TrainApiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "기차")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/train")
public class TrainController {
    private final TrainService stationService;
    private final TrainService  trainService;
    private final TrainApiService trainApiService;

    @GetMapping("/station")
    public AllStationResponse getAllStations() {
        AllStationResult result = stationService.getAllStations();

        List<AllStationResponse.Station> station = result.stations().stream()
                .map(stationResult -> new AllStationResponse.Station(
                        stationResult.id(),
                        stationResult.stationCode(),
                        stationResult.stationName()
                ))
                .toList();
        return new AllStationResponse(true, station);

    }
    @GetMapping("/route")
    public ResponseEntity<TrainRouteResponse> getTrains(@Valid @ModelAttribute GetTrainRouteRequest request) {
        GetTrainRoutesCommand command = request.toCommand();
        TrainRouteResult result = trainApiService.getTrainRoutes(command);
        return ResponseEntity.ok(TrainRouteResponse.from(result.routes(), result.hasNext())
        );
    }

    @GetMapping("/recommend")
    public ResponseEntity<RecommendTrainResponse> recommend(RecommendTrainCommand command) {
        RecommendTrainResult result = trainService.recommendTrain(command);
        return ResponseEntity.ok(RecommendTrainResponse.from(result));
    }
}
