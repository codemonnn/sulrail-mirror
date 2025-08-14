package com.codemon.sulrail.schedule.presentation.response;

import com.codemon.sulrail.schedule.application.option.TrainType;
import com.codemon.sulrail.schedule.application.result.SearchScheduleDetailResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record SearchScheduleDetailResponse(
        Boolean success,
        Long id,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Boolean aiCreated,
        Member owner,
        List<Region> regions,
        List<Plan> plans
) {
    public static SearchScheduleDetailResponse from(SearchScheduleDetailResult result) {
        return new SearchScheduleDetailResponse(
                true,
                result.id(),
                result.title(),
                result.startDate(),
                result.endDate(),
                result.aiCreated(),
                Member.from(result.owner()),
                result.regions().stream().map(Region::from).toList(),
                result.plans().stream().map(Plan::from).toList()
        );
    }

    record Member (
            Long id,
            String nickname
    ) {
        static Member from(SearchScheduleDetailResult.MemberResult result) {
            return new Member(result.id(),result.nickname());
        }
    }

    record Region (
            String code,
            String name
    ) {
        static Region from(SearchScheduleDetailResult.RegionResult result) {
            return new Region(result.code(),result.name());
        }
    }

    record Plan(
            String planType,
            Double distance,
            Integer	index,
            PlacePlan placePlan,
            TrainPlan trainPlan,
            CustomPlan customPlan
    ) {
        static Plan from(SearchScheduleDetailResult.PlanResult result) {
            return new Plan(
                    result.planType(),
                    result.distance(),
                    result.index(),
                    PlacePlan.from(result.placePlan()),
                    TrainPlan.from(result.trainPlan()),
                    CustomPlan.from(result.customPlan())
            );
        }
    }

    record PlacePlan(
            Long id,
            LocalDate date,
            LocalTime startTime,
            Place place
    ) {
        static PlacePlan from(SearchScheduleDetailResult.PlacePlanResult result) {
            return result == null
                    ? null
                    : new PlacePlan(result.id(), result.date(), result.time(), Place.from(result.place()));
        }
    }

    record Place(
            Long id,
            String name,
            String firstCategoryName,
            String secondCategoryName,
            String streetAddress,
            String lotAddress,
            Double latitude,
            Double longitude
    ) {
        static Place from(SearchScheduleDetailResult.PlaceResult result) {
            return new Place(
                    result.id(),
                    result.name(),
                    result.firstCategoryName(),
                    result.secondCategoryName(),
                    result.streetAddress(),
                    result.lotAddress(),
                    result.latitude(),
                    result.longitude()
            );
        }
    }

    record TrainPlan(
            Long id,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            Station departureStation,
            Station arrivalStation,
            TrainType trainType
    ) {
        static TrainPlan from(SearchScheduleDetailResult.TrainPlanResult result) {
            return result == null
                    ? null
                    : new TrainPlan(
                            result.id(),
                            result.departureTime(),
                            result.arrivalTime(),
                            Station.from(result.departureStation()),
                            Station.from(result.arrivalStation()),
                            result.trainType());
        }
    }

    record Station(
            Long id,
            String name,
            Double longitude,
            Double latitude
    ){
        static Station from(SearchScheduleDetailResult.StationResult result) {
            return new Station(result.id(), result.name(), result.latitude(), result.longitude());
        }
    }

    record CustomPlan(
            Long id,
            LocalDate date,
            LocalTime startTime,
            String title,
            String content,
            String address,
            Double latitude,
            Double longitude
    ) {
        static CustomPlan from(SearchScheduleDetailResult.CustomPlanResult result) {
            return result == null
                    ? null
                    : new CustomPlan(
                            result.id(),
                            result.date(),
                            result.startTime(),
                            result.title(),
                            result.content(),
                            result.address(),
                            result.latitude(),
                            result.longitude());
        }
    }
}
