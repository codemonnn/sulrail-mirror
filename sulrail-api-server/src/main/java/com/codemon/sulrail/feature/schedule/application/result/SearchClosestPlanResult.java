package com.codemon.sulrail.feature.schedule.application.result;

import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.schedule.constant.PlanTypeConstant;
import com.codemon.sulrail.feature.schedule.domain.CustomPlan;
import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import com.codemon.sulrail.feature.train.domain.Station;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record SearchClosestPlanResult(
        PlanResult plan
) {
    public static SearchClosestPlanResult from(Plan plan) {
        return new SearchClosestPlanResult(PlanResult.from(plan));
    }

    public record PlanResult(
            String planType,
            PlacePlanResult placePlan,
            TrainPlanResult trainPlan,
            CustomPlanResult customPlan
    ) {
        public static PlanResult from(Plan plan) {
            if (plan == null) {
                return null;
            }

            if (plan instanceof PlacePlan placePlan) {
                return new PlanResult(
                        PlanTypeConstant.PLACE,
                        PlacePlanResult.from(placePlan),
                        null,
                        null
                );
            }
            else if (plan instanceof TrainPlan trainPlan) {
                return new PlanResult(
                        PlanTypeConstant.TRAIN,
                        null,
                        TrainPlanResult.from(trainPlan),
                        null
                );
            }
            else if (plan instanceof CustomPlan customPlan) {
                return new PlanResult(
                        PlanTypeConstant.CUSTOM,
                        null,
                        null,
                        CustomPlanResult.from(customPlan)
                );
            }

            return null;
        }
    }

    public record PlacePlanResult(
            Long id,
            LocalDate date,
            LocalTime time,
            PlaceResult place
    ) {
        public static PlacePlanResult from(PlacePlan plan) {
            return new PlacePlanResult(plan.getId(), plan.getDate(), plan.getStartTime(), PlaceResult.from(plan.getPlace()));
        }
    }

    public record PlaceResult(
            Long id,
            String name,
            String firstCategoryName,
            String secondCategoryName,
            String streetAddress,
            String lotAddress,
            Double latitude,
            Double longitude
    ) {
        public static PlaceResult from(Place place) {
            return new PlaceResult(
                    place.getId(),
                    place.getName(),
                    place.getPlaceSecondCategory().getPlaceFirstCategory().getName(),
                    place.getPlaceSecondCategory().getName(),
                    place.getStreetAddress(),
                    place.getLotAddress(),
                    place.getLatitude(),
                    place.getLongitude()
            );
        }
    }

    public record TrainPlanResult(
            Long id,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            StationResult departureStation,
            StationResult arrivalStation,
            String trainType
    ) {
        public static TrainPlanResult from(TrainPlan plan) {
            return new TrainPlanResult(
                    plan.getId(),
                    plan.getDepartureTime(),
                    plan.getArrivalTime(),
                    StationResult.from(plan.getDepartureStation()),
                    StationResult.from(plan.getArrivalStation()),
                    plan.getTrainType().getGrade()
            );
        }
    }

    public record StationResult(
            Long id,
            String name,
            Double latitude,
            Double longitude
    ){
        public static StationResult from(Station station) {
            return new StationResult(station.getId(), station.getName(), station.getLatitude(), station.getLongitude());
        }
    }

    public record CustomPlanResult(
            Long id,
            LocalDate date,
            LocalTime startTime,
            String title,
            String content,
            String address,
            Double latitude,
            Double longitude
    ) {
        public static CustomPlanResult from(CustomPlan plan) {
            return new CustomPlanResult(
                    plan.getId(),
                    plan.getDate(),
                    plan.getStartTime(),
                    plan.getTitle(),
                    plan.getContent(),
                    plan.getAddress(),
                    plan.getLatitude(),
                    plan.getLongitude()
            );
        }
    }
}
