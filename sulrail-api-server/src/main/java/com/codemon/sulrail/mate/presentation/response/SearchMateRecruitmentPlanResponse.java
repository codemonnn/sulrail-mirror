package com.codemon.sulrail.mate.presentation.response;

import com.codemon.sulrail.schedule.application.option.TrainType;
import com.codemon.sulrail.mate.application.result.SearchMateRecruitmentPlanResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record SearchMateRecruitmentPlanResponse(
        Boolean success,
        List<Plan> plans
) {
    public static SearchMateRecruitmentPlanResponse from(SearchMateRecruitmentPlanResult result) {
        return new SearchMateRecruitmentPlanResponse(
                true,
                result.planResults().stream().map(Plan::from).toList()
        );
    }

    public record Plan(
        String planType,
        Integer distance,
        Integer index,
        PlacePlan placePlan,
        TrainPlan trainPlan,
        CustomPlan customPlan
    ) {
        static Plan from(SearchMateRecruitmentPlanResult.PlanResult result) {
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

    public record PlacePlan(
            Long id,
            LocalDate date,
            LocalTime startTime,
            Place place
    ) {
        static PlacePlan from(SearchMateRecruitmentPlanResult.PlacePlanResult result) {
            return result == null
                    ? null
                    : new PlacePlan(result.id(), result.date(), result.time(), Place.from(result.place()));
        }
    }

    public record Place(
            Long id,
            String name,
            String firstCategoryName,
            String secondCategoryName,
            String streetAddress,
            String lotAddress,
            Double latitude,
            Double longitude
    ) {
        static Place from(SearchMateRecruitmentPlanResult.PlaceResult result) {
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

    public record TrainPlan(
            Long id,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            Station departureStation,
            Station arrivalStation,
            String trainType
    ) {
        static TrainPlan from(SearchMateRecruitmentPlanResult.TrainPlanResult result) {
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

    public record Station(
            Long id,
            String name,
            Double longitude,
            Double latitude
    ){
        static Station from(SearchMateRecruitmentPlanResult.StationResult result) {
            return new Station(result.id(), result.name(), result.latitude(), result.longitude());
        }
    }

    public record CustomPlan(
            Long id,
            LocalDate date,
            LocalTime startTime,
            String title,
            String content,
            String address,
            Double latitude,
            Double longitude
    ) {
        static CustomPlan from(SearchMateRecruitmentPlanResult.CustomPlanResult result) {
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
