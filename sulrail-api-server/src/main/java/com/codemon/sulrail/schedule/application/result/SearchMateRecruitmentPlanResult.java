package com.codemon.sulrail.schedule.application.result;

import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.schedule.application.option.TrainType;
import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import com.codemon.sulrail.schedule.domain.CustomPlan;
import com.codemon.sulrail.schedule.domain.PlacePlan;
import com.codemon.sulrail.schedule.domain.Plan;
import com.codemon.sulrail.schedule.domain.TrainPlan;
import com.codemon.sulrail.train.domain.Station;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public record SearchMateRecruitmentPlanResult(
        List<PlanResult> planResults
) {
    public static SearchMateRecruitmentPlanResult from(List<Plan> plans) {
        List<PlanResult> planResults = new ArrayList<>();
        if (!plans.isEmpty()) {
            PlanResult prevPlanResult = PlanResult.from(plans.get(0));
            planResults.add(prevPlanResult);
            for (int i = 1; i < plans.size(); i++) {
                PlanResult currPlanResult = PlanResult.of(plans.get(i), prevPlanResult);
                planResults.add(currPlanResult);
                prevPlanResult = currPlanResult;
                log.info(planResults.toString());
            }
        }


        return new SearchMateRecruitmentPlanResult(planResults);
    }

    public record PlanResult(
            String planType,
            Double distance,
            PlacePlanResult placePlan,
            TrainPlanResult trainPlan,
            CustomPlanResult customPlan
    ) {
        private static double haversine(double lat1, double lon1, double lat2, double lon2) {
            double dLat = Math.toRadians(lat2 - lat1);
            double dLon = Math.toRadians(lon2 - lon1);

            double a = Math.pow(Math.sin(dLat / 2), 2)
                    + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                    * Math.pow(Math.sin(dLon / 2), 2);

            double c = 2 * Math.asin(Math.sqrt(a));
            return 6371.0 * c;
        }

        private static List<Double> getLatLng(PlanResult plan) {
            if (plan == null) {
                return null;
            }

            if (plan.placePlan != null && plan.placePlan.place != null) {
                return plan.placePlan.place.latitude != null && plan.placePlan.place.longitude != null
                        ? List.of(plan.placePlan.place.latitude, plan.placePlan.place.longitude)
                        : null;
            }

            else if (plan.trainPlan != null && plan.trainPlan.departureStation != null) {
                return plan.trainPlan.departureStation.latitude != null && plan.trainPlan.departureStation.longitude != null
                        ? List.of(plan.trainPlan.departureStation.latitude, plan.trainPlan.departureStation.longitude)
                        : null;
            }

            else if (plan.customPlan != null) {
                return plan.customPlan.latitude != null && plan.customPlan.longitude != null
                        ? List.of(plan.customPlan.latitude, plan.customPlan.longitude)
                        : null;
            }

            return null;
        }

        public static PlanResult of(Plan plan, PlanResult prevPlan) {
            PlanResult curr = PlanResult.from(plan);

            List<Double> prevLetLng = getLatLng(prevPlan);
            List<Double> currLetLng = getLatLng(curr);

            if (prevLetLng == null || currLetLng == null) {
                return curr;
            }

            return new PlanResult(
                    curr.planType(),
                    haversine(prevLetLng.getFirst(), prevLetLng.getLast(), currLetLng.getFirst(), currLetLng.getLast()),
                    curr.placePlan,
                    curr.trainPlan,
                    curr.customPlan
            );
        }

        public static PlanResult from(Plan plan) {
            if (plan instanceof PlacePlan placePlan) {
                return new PlanResult(
                        PlanTypeConstant.PLACE,
                        null,
                        PlacePlanResult.from(placePlan),
                        null,
                        null
                );
            }
            else if (plan instanceof TrainPlan trainPlan) {
                return new PlanResult(
                        PlanTypeConstant.TRAIN,
                        null,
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
            TrainType trainType
    ) {
        public static TrainPlanResult from(TrainPlan plan) {
            return new TrainPlanResult(
                    plan.getId(),
                    plan.getArriveTime(),
                    plan.getArriveTime(),
                    StationResult.from(plan.getStartStation()),
                    StationResult.from(plan.getEndStation()),
                    plan.getTrainType()
            );
        }
    }

    public record StationResult(
            Long id,
            String name,
            Double longitude,
            Double latitude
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
