package com.codemon.sulrail.feature.schedule.presentation.response;

import com.codemon.sulrail.feature.schedule.application.result.SearchClosestPlanResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record SearchClosestPlanResponse(
        Boolean success,
        Plan plan
) {
    public static SearchClosestPlanResponse from(SearchClosestPlanResult result) {
        return new SearchClosestPlanResponse(
                true,
                Plan.from(result.plan())
        );
    }

    record Plan(
            String planType,
            PlacePlan placePlan,
            TrainPlan trainPlan,
            CustomPlan customPlan
    ) {
        static Plan from(SearchClosestPlanResult.PlanResult result) {
            if (result == null) {
                return null;
            }

            return new Plan(
                    result.planType(),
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
        static PlacePlan from(SearchClosestPlanResult.PlacePlanResult result) {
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
        static Place from(SearchClosestPlanResult.PlaceResult result) {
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
        static TrainPlan from(SearchClosestPlanResult.TrainPlanResult result) {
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
        static Station from(SearchClosestPlanResult.StationResult result) {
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
        static CustomPlan from(SearchClosestPlanResult.CustomPlanResult result) {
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
