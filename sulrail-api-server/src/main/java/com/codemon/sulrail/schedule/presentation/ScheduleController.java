package com.codemon.sulrail.schedule.presentation;


import com.codemon.sulrail.schedule.application.ScheduleService;
import com.codemon.sulrail.schedule.application.command.*;
import com.codemon.sulrail.schedule.application.result.*;
import com.codemon.sulrail.schedule.presentation.request.*;
import com.codemon.sulrail.schedule.presentation.response.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "스케줄")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/schedule")
public class ScheduleController {
    private final ScheduleService scheduleService;

    @GetMapping
    public ResponseEntity<SearchScheduleResponse> searchSchedule(@ModelAttribute SearchScheduleRequest request) {
        SearchScheduleCommand command = request.toCommand();

        SearchScheduleResult result = scheduleService.searchSchedule(command);

        return ResponseEntity.ok(SearchScheduleResponse.from(result));
    }

    @PostMapping
    public ResponseEntity<CreateScheduleResponse> createSchedule(@RequestBody @Valid CreateScheduleRequest request) {
        CreateScheduleCommand command = request.toCommand();

        CreateScheduleResult result = scheduleService.createSchedule(command);

        return ResponseEntity.ok(CreateScheduleResponse.from(result));
    }

    @DeleteMapping("/{schedule-id}")
    public ResponseEntity<DeleteScheduleResponse> deleteSchedule(@PathVariable("schedule-id") Long scheduleId) {
        scheduleService.deleteSchedule(scheduleId);

        return ResponseEntity.ok(new DeleteScheduleResponse(true));
    }

    @PostMapping("/plan/place")
    public ResponseEntity<CreatePlanResponse> createPlacePlan(@RequestBody @Valid CreatePlacePlanRequest request) {
        CreatePlacePlanCommand command = request.toCommand();

        CreatePlacePlanResult result = scheduleService.createPlacePlan(command);

        return ResponseEntity.ok(CreatePlanResponse.from(result));
    }

    @PatchMapping("/plan/place")
    public ResponseEntity<UpdatePlacePlanResponse> updatePlacePlan(@RequestBody @Valid UpdatePlacePlanRequest request) {
        UpdatePlacePlanCommand command = request.toCommand();

        scheduleService.updatePlacePlan(command);

        return ResponseEntity.ok(new UpdatePlacePlanResponse(true));
    }

    @PostMapping("/plan/custom")
    public ResponseEntity<CreatePlanResponse> createCustomPlan(@RequestBody @Valid CreateCustomPlanRequest request) {
        CreateCustomPlanCommand command = request.toCommand();
        CreateCustomPlanResult result = scheduleService.createCustomPlan(command);
        return ResponseEntity.ok(CreatePlanResponse.from(result));
    }

    @PostMapping("/plan/train")
    public ResponseEntity<CreatePlanResponse> createTrainPlan(@RequestBody @Valid CreateTrainPlanRequest request) {
        CreateTrainPlanCommand command = request.toCommand();

        CreateTrainPlanResult result = scheduleService.createTrainPlan(command);

        return ResponseEntity.ok(CreatePlanResponse.from(result));
    }
}
