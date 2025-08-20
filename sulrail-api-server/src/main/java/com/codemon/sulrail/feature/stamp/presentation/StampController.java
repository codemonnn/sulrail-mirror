package com.codemon.sulrail.feature.stamp.presentation;

import com.codemon.sulrail.feature.stamp.application.StampService;
import com.codemon.sulrail.feature.stamp.application.command.CreateStampCommand;
import com.codemon.sulrail.feature.stamp.application.result.CreateStampResult;
import com.codemon.sulrail.feature.stamp.application.result.StampCountResult;
import com.codemon.sulrail.feature.stamp.application.result.StampListResult;
import com.codemon.sulrail.feature.stamp.application.result.StampResult;
import com.codemon.sulrail.feature.stamp.presentation.request.CreateStampRequest;
import com.codemon.sulrail.feature.stamp.presentation.response.CreateStampResponse;
import com.codemon.sulrail.feature.stamp.presentation.response.StampCountResponse;
import com.codemon.sulrail.feature.stamp.presentation.response.StampListResponse;
import com.codemon.sulrail.feature.stamp.presentation.response.StampResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "스탬프")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/stamp")
public class StampController {
    private final StampService stampService;

    @PostMapping
    public ResponseEntity<CreateStampResponse> createStamp(@Valid @RequestBody CreateStampRequest request){
        CreateStampCommand command = request.toCommand();
        CreateStampResult result = stampService.createStamp(command);

        return ResponseEntity.ok(CreateStampResponse.from(result));
    }

    @GetMapping
    public ResponseEntity<StampResponse> readMyStamps() {
        StampResult result = stampService.readMyStamps();
        return ResponseEntity.ok(StampResponse.from(result));
    }

    @GetMapping("/count")
    public ResponseEntity<StampCountResponse> getStampCounts() {
        StampCountResult result = stampService.getStampCounts();
        return ResponseEntity.ok(StampCountResponse.from(result));
    }

    @GetMapping("/all-list")
    public ResponseEntity<StampListResponse> readAllStampsSplit() {
        StampListResult result = stampService.readAllStampsSplit();
        return ResponseEntity.ok(StampListResponse.from(result));
    }
}
