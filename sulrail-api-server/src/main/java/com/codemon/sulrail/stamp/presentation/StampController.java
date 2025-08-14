package com.codemon.sulrail.stamp.presentation;

import com.codemon.sulrail.stamp.application.StampService;
import com.codemon.sulrail.stamp.application.command.CreateStampCommand;
import com.codemon.sulrail.stamp.application.result.CreateStampResult;
import com.codemon.sulrail.stamp.presentation.request.CreateStampRequest;
import com.codemon.sulrail.stamp.presentation.response.CreateStampResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
        CreateStampCommand command = new CreateStampCommand(
                request.latitude(),
                request.longitude()
        );
        CreateStampResult result = stampService.createStamp(command);

        return ResponseEntity.ok(new CreateStampResponse(result.success()));
    }
}
