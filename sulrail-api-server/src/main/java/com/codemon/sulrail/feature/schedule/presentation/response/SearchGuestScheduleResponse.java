package com.codemon.sulrail.feature.schedule.presentation.response;

import com.codemon.sulrail.feature.schedule.application.result.SearchGuestScheduleResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record SearchGuestScheduleResponse(
        Boolean success,
        List<Mate> mates
) {
    public static SearchGuestScheduleResponse from(SearchGuestScheduleResult result) {
        return new SearchGuestScheduleResponse(
                true,
                result.mates().stream().map(Mate::from).toList()
        );
    }

    record Mate (
            Long id,
            String title,
            List<Plan> plans
    ) {
        static Mate from(SearchGuestScheduleResult.MateResult result) {
            return new Mate(result.id(), result.title(), result.plans().stream().map(Plan::from).toList());
        }
    }

    record Plan(
            String planType,
            Integer distance,
            Integer	index,
            PlacePlan placePlan,
            TrainPlan trainPlan,
            CustomPlan customPlan
    ) {
        static Plan from(SearchGuestScheduleResult.PlanResult result) {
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
        static PlacePlan from(SearchGuestScheduleResult.PlacePlanResult result) {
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
        static Place from(SearchGuestScheduleResult.PlaceResult result) {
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
            String trainType
    ) {
        static TrainPlan from(SearchGuestScheduleResult.TrainPlanResult result) {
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
        static Station from(SearchGuestScheduleResult.StationResult result) {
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
        static CustomPlan from(SearchGuestScheduleResult.CustomPlanResult result) {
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
