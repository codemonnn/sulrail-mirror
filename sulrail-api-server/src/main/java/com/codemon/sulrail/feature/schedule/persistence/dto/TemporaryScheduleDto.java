package com.codemon.sulrail.feature.schedule.persistence.dto;


import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@RedisHash(value = "TemporarySchedule", timeToLive = 60 * 60)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class TemporaryScheduleDto {
    @Id
    private String aiCreationId;
    private Long ownerId;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<PlanDto> plans;

    public static TemporaryScheduleDto from(Schedule schedule, List<Plan> plans) {
        List<PlanDto> planDtos = plans.stream().map(plan -> {
            if (plan instanceof PlacePlan placePlan) {
                return PlacePlanDto.from(placePlan);
            } else if (plan instanceof TrainPlan trainPlan) {
                return TrainPlanDto.from(trainPlan);
            } else {
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());

        double sequence = 0.0;
        for (PlanDto dto : planDtos) {
            dto.setSequence(sequence += 10000.0);
        }
        return new TemporaryScheduleDto(
                UUID.randomUUID().toString(),
                schedule.getOwner().getId(),
                schedule.getTitle(),
                schedule.getStartDate(),
                schedule.getEndDate(),
                planDtos
        );
    }
}
