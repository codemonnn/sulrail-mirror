package com.codemon.sulrail.schedule.presentation;


import com.codemon.sulrail.schedule.application.ScheduleService;
import com.codemon.sulrail.schedule.application.command.CreateCustomPlanCommand;
import com.codemon.sulrail.schedule.application.command.CreatePlacePlanCommand;
import com.codemon.sulrail.schedule.application.command.CreateScheduleCommand;
import com.codemon.sulrail.schedule.application.command.SearchScheduleCommand;
import com.codemon.sulrail.schedule.application.result.CreateCustomPlanResult;
import com.codemon.sulrail.schedule.application.result.CreatePlacePlanResult;
import com.codemon.sulrail.schedule.application.result.CreateScheduleResult;
import com.codemon.sulrail.schedule.application.result.SearchScheduleResult;
import com.codemon.sulrail.schedule.presentation.request.CreateCustomPlanRequest;
import com.codemon.sulrail.schedule.presentation.request.CreatePlacePlanRequest;
import com.codemon.sulrail.schedule.presentation.request.CreateScheduleRequest;
import com.codemon.sulrail.schedule.presentation.request.SearchScheduleRequest;
import com.codemon.sulrail.schedule.presentation.response.CreatePlanResponse;
import com.codemon.sulrail.schedule.presentation.response.CreateScheduleResponse;
import com.codemon.sulrail.schedule.presentation.response.DeleteScheduleResponse;
import com.codemon.sulrail.schedule.presentation.response.SearchScheduleResponse;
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

    @PostMapping("/plan/custom")
    public ResponseEntity<CreatePlanResponse> createCustomPlan(@RequestBody @Valid CreateCustomPlanRequest request) {
        CreateCustomPlanCommand command = request.toCommand();
        CreateCustomPlanResult result = scheduleService.createCustomPlan(command);
        return ResponseEntity.ok(CreatePlanResponse.from(result));
    }

}
