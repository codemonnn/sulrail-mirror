package com.codemon.sulrail.schedule.presentation;


import com.codemon.sulrail.schedule.application.ScheduleService;
import com.codemon.sulrail.schedule.application.command.CreateCustomPlanCommand;
import com.codemon.sulrail.schedule.application.command.CreatePlacePlanCommand;
import com.codemon.sulrail.schedule.application.command.CreateScheduleCommand;
import com.codemon.sulrail.schedule.application.command.CreateTrainPlanCommand;
import com.codemon.sulrail.schedule.application.command.SearchScheduleCommand;
import com.codemon.sulrail.schedule.application.command.UpdatePlacePlanCommand;
import com.codemon.sulrail.schedule.application.command.UpdatePlanSequenceCommand;
import com.codemon.sulrail.schedule.application.result.CreateCustomPlanResult;
import com.codemon.sulrail.schedule.application.result.CreatePlacePlanResult;
import com.codemon.sulrail.schedule.application.result.CreateScheduleResult;
import com.codemon.sulrail.schedule.application.result.CreateTrainPlanResult;
import com.codemon.sulrail.schedule.application.result.SearchScheduleDetailResult;
import com.codemon.sulrail.schedule.application.result.SearchScheduleResult;
import com.codemon.sulrail.schedule.presentation.request.CreateCustomPlanRequest;
import com.codemon.sulrail.schedule.presentation.request.CreatePlacePlanRequest;
import com.codemon.sulrail.schedule.presentation.request.CreateScheduleRequest;
import com.codemon.sulrail.schedule.presentation.request.CreateTrainPlanRequest;
import com.codemon.sulrail.schedule.presentation.request.SearchScheduleRequest;
import com.codemon.sulrail.schedule.presentation.request.UpdatePlacePlanRequest;
import com.codemon.sulrail.schedule.presentation.request.UpdatePlanSequenceRequest;
import com.codemon.sulrail.schedule.presentation.response.CreatePlanResponse;
import com.codemon.sulrail.schedule.presentation.response.CreateScheduleResponse;
import com.codemon.sulrail.schedule.presentation.response.DeletePlanResponse;
import com.codemon.sulrail.schedule.presentation.response.DeleteScheduleResponse;
import com.codemon.sulrail.schedule.presentation.response.SearchScheduleDetailResponse;
import com.codemon.sulrail.schedule.presentation.response.SearchScheduleResponse;
import com.codemon.sulrail.schedule.presentation.response.UpdatePlacePlanResponse;
import com.codemon.sulrail.schedule.presentation.response.UpdatePlanSequenceResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @PatchMapping("/plan/sequence")
    public ResponseEntity<UpdatePlanSequenceResponse> updatePlanSequence(@RequestBody @Valid UpdatePlanSequenceRequest request) {
        UpdatePlanSequenceCommand command = request.toCommand();

        scheduleService.updatePlanSequence(command);

        return ResponseEntity.ok(new UpdatePlanSequenceResponse(true));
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

    @DeleteMapping("/plan/{plan-id}")
    public ResponseEntity<DeletePlanResponse> deletePlan(@PathVariable("plan-id") Long planId) {
        scheduleService.deletePlan(planId);

        return ResponseEntity.ok(new DeletePlanResponse(true));
    }

    @GetMapping("/{schedule-id}")
    public ResponseEntity<SearchScheduleDetailResponse> searchSheduleDetail(@PathVariable("schedule-id") Long scheduleId) {
        SearchScheduleDetailResult result = scheduleService.searchScheduleDetail(scheduleId);

        return ResponseEntity.ok(SearchScheduleDetailResponse.from(result));
    }
}
