package com.codemon.sulrail.feature.schedule.presentation;


import com.codemon.sulrail.feature.schedule.application.ScheduleAiService;
import com.codemon.sulrail.feature.schedule.application.command.ConfirmAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.FindAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.RecreateAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.result.ConfirmAiScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.CreateAiScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.RecreateAiScheduleResult;
import com.codemon.sulrail.feature.schedule.application.command.SearchGuestScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.result.SearchGuestScheduleResult;
import com.codemon.sulrail.feature.schedule.presentation.request.ConfirmAiScheduleRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.RecreateAiScheduleRequest;
import com.codemon.sulrail.feature.schedule.presentation.response.ConfirmAiScheduleResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.CreateAiScheduleResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.CreateGuestScheduleResponse;
import com.codemon.sulrail.feature.schedule.application.ScheduleService;
import com.codemon.sulrail.feature.schedule.application.command.CreateAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.CreateScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.SearchScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.result.FindAiScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.CreateScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchScheduleDetailResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchScheduleResult;
import com.codemon.sulrail.feature.schedule.presentation.request.CreateAiScheduleRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.CreateGuestScheduleRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.CreateScheduleRequest;
import com.codemon.sulrail.feature.schedule.presentation.request.SearchScheduleRequest;
import com.codemon.sulrail.feature.schedule.presentation.response.FindAiScheduleResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.CreateScheduleResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.DeleteScheduleResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.RecreateAiScheduleResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.SearchGuestScheduleResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.SearchScheduleDetailResponse;
import com.codemon.sulrail.feature.schedule.presentation.response.SearchScheduleResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "스케줄")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/schedule")
public class ScheduleController {
    private final ScheduleService scheduleService;
    private final ScheduleAiService scheduleAiService;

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

    @GetMapping("/{schedule-id}")
    public ResponseEntity<SearchScheduleDetailResponse> searchScheduleDetail(@PathVariable("schedule-id") Long scheduleId) {
        SearchScheduleDetailResult result = scheduleService.searchScheduleDetail(scheduleId);

        return ResponseEntity.ok(SearchScheduleDetailResponse.from(result));
    }

    @PostMapping("/ai-creation")
    public ResponseEntity<CreateAiScheduleResponse> createAiSchedule(@RequestBody @Valid CreateAiScheduleRequest request) {
        CreateAiScheduleCommand command = request.toCommand();

        CreateAiScheduleResult result = scheduleAiService.createAiSchedule(command);

        return ResponseEntity.ok(CreateAiScheduleResponse.from(result));
    }

    @PostMapping("/ai-creation/recreate")
    public ResponseEntity<RecreateAiScheduleResponse> recreateAiSchedule(@RequestBody @Valid RecreateAiScheduleRequest request) {
        RecreateAiScheduleCommand command = request.toCommand();

        RecreateAiScheduleResult result = scheduleAiService.recreateAiSchedule(command);

        return ResponseEntity.ok(RecreateAiScheduleResponse.from(result));
    }

    @PostMapping("/ai-creation/confirm")
    public ResponseEntity<ConfirmAiScheduleResponse> confirmAiSchedule(@RequestBody @Valid ConfirmAiScheduleRequest request) {
        ConfirmAiScheduleCommand command = request.toCommand();

        ConfirmAiScheduleResult result = scheduleAiService.confirmAiSchedule(command);

        return ResponseEntity.ok(ConfirmAiScheduleResponse.from(result));
    }


    @GetMapping("/ai-creation/{ai-creation-id}")
    public ResponseEntity<FindAiScheduleResponse> findAiSchedule(@PathVariable("ai-creation-id") String aiCreationId) {
        FindAiScheduleCommand command = new FindAiScheduleCommand(aiCreationId);

        FindAiScheduleResult result = scheduleAiService.findAiSchedule(command);

        return ResponseEntity.ok(FindAiScheduleResponse.from(result));
    }

    @PostMapping("/{schedule-id}/mate")
    public ResponseEntity<CreateGuestScheduleResponse> createGuestSchedule(
            @PathVariable("schedule-id") Long scheduleId,
            @RequestBody @Valid CreateGuestScheduleRequest request
    ) {
        scheduleService.insertMateToScheduleOfGuest(scheduleId, request.mateRecruitmentId());

        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateGuestScheduleResponse(true));
    }

    @GetMapping("/{schedule-id}/guest")
    public ResponseEntity<SearchGuestScheduleResponse> searchGuestSchedule(
            @PathVariable("schedule-id") Long scheduleId,
            @RequestParam("date") LocalDate date
    ) {
        SearchGuestScheduleCommand command = new SearchGuestScheduleCommand(scheduleId, date);

        SearchGuestScheduleResult result = scheduleService.searchGuestSchedule(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(SearchGuestScheduleResponse.from(result));
    }
}
