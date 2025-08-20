package com.codemon.sulrail.feature.schedule.application.result;

import com.codemon.sulrail.common.util.DistanceCalculator;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.schedule.constant.PlanTypeConstant;
import com.codemon.sulrail.feature.schedule.domain.CustomPlan;
import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import com.codemon.sulrail.feature.train.domain.Station;
import org.hibernate.Hibernate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record SearchGuestScheduleResult(
    List<MateResult> mates
) {
    public static SearchGuestScheduleResult from(Map<MateRecruitment, List<Plan>> mateToPlans) {
        Set<MateRecruitment> mateRecruitments = mateToPlans.keySet();
        
        return new SearchGuestScheduleResult(mateRecruitments.stream()
                .map(mateRecruitment -> MateResult.of(mateRecruitment, mateToPlans.get(mateRecruitment)))
                .toList()
        );
    }
    
    public record MateResult(
            Long id,
            String title,
            List<PlanResult> plans
    ) {
        public static MateResult of(MateRecruitment mateRecruitment, List<Plan> plans) {
            List<PlanResult> planResults = new ArrayList<>();

            if (!plans.isEmpty()) {
                PlanResult prevPlanResult = PlanResult.from(plans.get(0));
                planResults.add(prevPlanResult);
                for (int i = 1; i < plans.size(); i++) {
                    PlanResult currPlanResult = PlanResult.of(plans.get(i), prevPlanResult);
                    planResults.add(currPlanResult);
                    prevPlanResult = currPlanResult;
                }
            }
            
            return new MateResult(mateRecruitment.getId(), mateRecruitment.getTitle(), planResults);
        }
    }

    public record PlanResult(
            String planType,
            Integer distance,
            Integer	index,
            PlacePlanResult placePlan,
            TrainPlanResult trainPlan,
            CustomPlanResult customPlan
    ) {
        private static final Integer FIRST_INDEX = 1;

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

            LocalDate prevDate = null;
            if (prevPlan.placePlan != null) {
                prevDate = prevPlan.placePlan.date;
            }
            else if (prevPlan.trainPlan != null) {
                prevDate = prevPlan.trainPlan.departureTime.toLocalDate();
            }
            else if (prevPlan.customPlan != null) {
                prevDate = prevPlan.customPlan.date;
            }

            Integer thisIndex = plan.getDate().equals(prevDate) ? prevPlan.index + 1 : FIRST_INDEX;

            List<Double> prevLetLng = getLatLng(prevPlan);
            List<Double> currLetLng = getLatLng(curr);

            if (prevLetLng == null || currLetLng == null) {
                return new PlanResult(
                        curr.planType(),
                        null,
                        thisIndex,
                        curr.placePlan,
                        curr.trainPlan,
                        curr.customPlan
                );
            }

            return new PlanResult(
                    curr.planType(),
                    DistanceCalculator.calculateDistanceByMeter(prevLetLng.getFirst(), prevLetLng.getLast(), currLetLng.getFirst(), currLetLng.getLast()),
                    thisIndex,
                    curr.placePlan,
                    curr.trainPlan,
                    curr.customPlan
            );
        }

        public static PlanResult from(Plan plan) {
            Plan actualPlan = (Plan) Hibernate.unproxy(plan);

            if (actualPlan instanceof PlacePlan placePlan) {
                return new PlanResult(
                        PlanTypeConstant.PLACE,
                        null,
                        FIRST_INDEX,
                        PlacePlanResult.from(placePlan),
                        null,
                        null
                );
            }
            else if (actualPlan instanceof TrainPlan trainPlan) {
                return new PlanResult(
                        PlanTypeConstant.TRAIN,
                        null,
                        FIRST_INDEX,
                        null,
                        TrainPlanResult.from(trainPlan),
                        null
                );
            }
            else if (actualPlan instanceof CustomPlan customPlan) {
                return new PlanResult(
                        PlanTypeConstant.CUSTOM,
                        null,
                        FIRST_INDEX,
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
