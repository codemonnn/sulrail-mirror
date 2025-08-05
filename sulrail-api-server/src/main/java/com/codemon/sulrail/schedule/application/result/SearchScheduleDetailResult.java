package com.codemon.sulrail.schedule.application.result;

import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.region.domain.Region;
import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import com.codemon.sulrail.schedule.domain.CustomPlan;
import com.codemon.sulrail.schedule.domain.PlacePlan;
import com.codemon.sulrail.schedule.domain.Plan;
import com.codemon.sulrail.schedule.domain.Schedule;
import com.codemon.sulrail.schedule.domain.TrainPlan;
import com.codemon.sulrail.train.domain.Station;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record SearchScheduleDetailResult(
        Long id,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Boolean aiCreated,
        MemberResult owner,
        Set<String> regionNames,
        List<PlanResult> plans
) {
    // 서울11, 부산26, 대구27, 인천28, 광주29, 대전30, 울산31, 세종36
    private static final Set<String> metropolitanCities = Set.of("11", "26", "27", "28", "29", "30", "31", "36");
    private static final Set<String> lengthTreeCities = Set.of("남양주시", "동두천시", "의정부시", "서귀포시");

    public static SearchScheduleDetailResult of(Schedule schedule, List<Plan> plans) {
        Set<String> name = new HashSet<>();
        for (Plan plan : plans) {
            if (plan instanceof PlacePlan placePlan) {
                Region region = placePlan.getPlace().getRegion();
                if (metropolitanCities.contains(region.getCode().substring(0, 2))) {
                    name.add(region.getSdName().substring(0, 2));
                }
                else {
                    if (lengthTreeCities.contains(region.getSggName())) {
                        name.add(region.getSggName().substring(0, 3));
                    }
                    else {
                        name.add(region.getSggName().substring(0, 2));
                    }
                }
            }
        }

        return new SearchScheduleDetailResult(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getStartDate(),
                schedule.getEndDate(),
                schedule.getAiCreated(),
                MemberResult.from(schedule.getOwner()),
                name,
                plans.stream().map(PlanResult::from).toList()
        );
    }

    public record MemberResult (
            Long id,
            String nickname
    ) {
        public static MemberResult from(Member member) {
            return new MemberResult(member.getId(),member.getNickname());
        }
    }

    public record PlanResult(
            String planType,
            Double distance,
            PlacePlanResult placePlan,
            TrainPlanResult trainPlan,
            CustomPlanResult customPlan
    ) {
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
            StationResult arrivalStation
    ) {
        public static TrainPlanResult from(TrainPlan plan) {
            return new TrainPlanResult(
                    plan.getId(),
                    plan.getArriveTime(),
                    plan.getArriveTime(),
                    StationResult.from(plan.getStartStation()),
                    StationResult.from(plan.getEndStation())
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
