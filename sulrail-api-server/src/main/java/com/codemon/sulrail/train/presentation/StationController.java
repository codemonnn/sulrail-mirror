package com.codemon.sulrail.train.presentation;

import com.codemon.sulrail.train.application.StationService;
import com.codemon.sulrail.train.presentation.response.AllStationResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "train")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/train")
public class StationController {
    private final StationService stationService;

    @GetMapping("/station")
    public AllStationResponse getAllStations() {
        return stationService.getAllStations();
    }
}
