package com.codemon.sulrail.schedule.presentation;


import com.codemon.sulrail.schedule.application.ScheduleService;
import com.codemon.sulrail.schedule.application.command.CreateScheduleCommand;
import com.codemon.sulrail.schedule.application.result.CreateScheduleResult;
import com.codemon.sulrail.schedule.presentation.request.CreateScheduleRequest;
import com.codemon.sulrail.schedule.presentation.response.CreateScheduleResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "스케줄")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/schedule")
public class ScheduleController {
    private final ScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<CreateScheduleResponse> createSchedule(@ModelAttribute @Valid CreateScheduleRequest request) {
        CreateScheduleCommand command = request.toCommand();

        CreateScheduleResult result = scheduleService.createSchedule(command);

        return ResponseEntity.ok(CreateScheduleResponse.from(result));
    }
}
