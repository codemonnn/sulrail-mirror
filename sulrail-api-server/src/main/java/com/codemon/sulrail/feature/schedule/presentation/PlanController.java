package com.codemon.sulrail.feature.schedule.presentation;

import com.codemon.sulrail.feature.schedule.application.PlanService;
import com.codemon.sulrail.feature.schedule.application.command.CreateCustomPlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.CreatePlacePlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.CreateTrainPlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.UpdateCustomPlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.UpdatePlacePlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.UpdatePlanSequenceCommand;
import com.codemon.sulrail.feature.schedule.application.result.CreateCustomPlanResult;
import com.codemon.sulrail.feature.schedule.application.result.CreatePlacePlanResult;
import com.codemon.sulrail.feature.schedule.application.result.CreateTrainPlanResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchClosestPlanResult;
import com.codemon.sulrail.feature.schedule.presentation.request.CreateCustomPlanRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.CreatePlacePlanRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.CreateTrainPlanRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.UpdateCustomPlanRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.UpdatePlacePlanRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.UpdatePlanSequenceRequest;
import com.codemon.sulrail.feature.schedule.presentation.response.CreatePlanResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.DeletePlanResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.SearchClosestPlanResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.UpdateCustomPlanResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.UpdatePlacePlanResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.UpdatePlanSequenceResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "스케줄")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/schedule/plan")
public class PlanController {
    private final PlanService planService;

    @PatchMapping("/sequence")
    public ResponseEntity<UpdatePlanSequenceResponse> updatePlanSequence(@RequestBody @Valid UpdatePlanSequenceRequest request) {
        UpdatePlanSequenceCommand command = request.toCommand();

        planService.updatePlanSequence(command);

        return ResponseEntity.ok(new UpdatePlanSequenceResponse(true));
    }

    @PostMapping("/place")
    public ResponseEntity<CreatePlanResponse> createPlacePlan(@RequestBody @Valid CreatePlacePlanRequest request) {
        CreatePlacePlanCommand command = request.toCommand();

        CreatePlacePlanResult result = planService.createPlacePlan(command);

        return ResponseEntity.ok(CreatePlanResponse.from(result));
    }

    @PostMapping("/custom")
    public ResponseEntity<CreatePlanResponse> createCustomPlan(@RequestBody @Valid CreateCustomPlanRequest request) {
        CreateCustomPlanCommand command = request.toCommand();
        CreateCustomPlanResult result = planService.createCustomPlan(command);
        return ResponseEntity.ok(CreatePlanResponse.from(result));
    }

    @PostMapping("/train")
    public ResponseEntity<CreatePlanResponse> createTrainPlan(@RequestBody @Valid CreateTrainPlanRequest request) {
        CreateTrainPlanCommand command = request.toCommand();

        CreateTrainPlanResult result = planService.createTrainPlan(command);

        return ResponseEntity.ok(CreatePlanResponse.from(result));
    }

    @GetMapping("/closest")
    public ResponseEntity<SearchClosestPlanResponse> searchClosestPlan() {
        SearchClosestPlanResult result = planService.searchClosestPlan();

        return ResponseEntity.ok(SearchClosestPlanResponse.from(result));
    }

    @PatchMapping("/place")
    public ResponseEntity<UpdatePlacePlanResponse> updatePlacePlan(@RequestBody @Valid UpdatePlacePlanRequest request) {
        UpdatePlacePlanCommand command = request.toCommand();

        planService.updatePlacePlan(command);

        return ResponseEntity.ok(new UpdatePlacePlanResponse(true));
    }

    @PatchMapping("/custom")
    public ResponseEntity<UpdateCustomPlanResponse> updateCustomPlan(@RequestBody @Valid UpdateCustomPlanRequest request) {
        UpdateCustomPlanCommand command = request.toCommand();

        planService.updateCustomPlan(command);

        return ResponseEntity.ok(new UpdateCustomPlanResponse(true));
    }

    @DeleteMapping("/{plan-id}")
    public ResponseEntity<DeletePlanResponse> deletePlan(@PathVariable("plan-id") Long planId) {
        planService.deletePlan(planId);

        return ResponseEntity.ok(new DeletePlanResponse(true));
    }
}
