package com.codemon.sulrail.feature.region.presentation;

import com.codemon.sulrail.feature.region.presentation.response.SearchRegionResponse;
import com.codemon.sulrail.feature.region.application.RegionService;
import com.codemon.sulrail.feature.region.application.result.SearchRegionResult;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "지역")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/region")
public class RegionController {
    private final RegionService regionService;

    @GetMapping
    public SearchRegionResponse searchSggs() {
        SearchRegionResult result = regionService.searchRegions();

        return SearchRegionResponse.from(result);
    }
}
