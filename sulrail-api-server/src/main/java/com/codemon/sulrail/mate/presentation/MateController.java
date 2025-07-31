package com.codemon.sulrail.mate.presentation;

import com.codemon.sulrail.mate.application.MateService;
import com.codemon.sulrail.mate.application.command.RecruitMateCommand;
import com.codemon.sulrail.mate.presentation.request.RecruitMateRequest;
import com.codemon.sulrail.mate.presentation.response.RecruitMateResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "동행")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/mate")
public class MateController {
    private final MateService mateService;

    @PostMapping
    public ResponseEntity<RecruitMateResponse> recruitMate(@RequestBody @Valid RecruitMateRequest request) {
        RecruitMateCommand command = request.toCommand();

        mateService.recruitMate(command);

        return ResponseEntity.ok(new RecruitMateResponse(true));

    }
}
