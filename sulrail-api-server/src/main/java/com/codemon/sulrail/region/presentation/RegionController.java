package com.codemon.sulrail.region.presentation;

import com.codemon.sulrail.region.application.RegionService;
import com.codemon.sulrail.region.application.result.SearchRegionResult;
import com.codemon.sulrail.region.presentation.response.SearchRegionResponse;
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
