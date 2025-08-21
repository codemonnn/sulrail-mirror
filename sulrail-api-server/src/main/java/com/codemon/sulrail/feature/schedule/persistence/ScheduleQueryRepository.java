package com.codemon.sulrail.feature.schedule.persistence;

import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.place.domain.QPlace;
import com.codemon.sulrail.feature.region.domain.QRegion;
import com.codemon.sulrail.feature.schedule.application.command.SearchScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.option.ScheduleSort;
import com.codemon.sulrail.feature.schedule.domain.QPlacePlan;
import com.codemon.sulrail.feature.schedule.domain.QSchedule;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class ScheduleQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;
    private final Set<String> provinceNames = new HashSet<>();
    private final Set<String> threeCharCityNames = new HashSet<>();

    protected ScheduleQueryRepository(JPAQueryFactory jpaQueryFactory) {
        this.jpaQueryFactory = jpaQueryFactory;
        provinceNames.add("경기도");
        provinceNames.add("강원도");
        provinceNames.add("강원특별자치도");
        provinceNames.add("충청북도");
        provinceNames.add("충청남도");
        provinceNames.add("경상북도");
        provinceNames.add("경상남도");
        provinceNames.add("전라북도");
        provinceNames.add("전라남도");

        threeCharCityNames.add("남양주시");
        threeCharCityNames.add("의정부시");
        threeCharCityNames.add("동두천시");
    }

    public Map<Long, List<String>> findRegionNamesByScheduleIds(List<Long> scheduleIds) {
        QPlacePlan placePlan = QPlacePlan.placePlan;
        QPlace place = QPlace.place;
        QRegion region = QRegion.region;

        Map<Long, List<Tuple>> scheduleIdToSdNamesMap = jpaQueryFactory
                .select(Projections.tuple(placePlan.schedule.id, region.sdName, region.sggName))
                .from(placePlan)
                .join(placePlan.place, place)
                .join(place.region, region)
                .where(
                        placePlan.schedule.id.in(scheduleIds),
                        placePlan.isDeleted.isFalse()
                )
                .orderBy(placePlan.date.asc(), placePlan.sequence.asc())
                .fetch()
                .stream()
                .collect(
                        Collectors.groupingBy(tuple -> tuple.get(0, Long.class),
                        Collectors.mapping(tuple -> tuple, Collectors.toList())
                ));

        Map<Long, List<String>> processedMap = new HashMap<>();
        for (Map.Entry<Long, List<Tuple>> entry : scheduleIdToSdNamesMap.entrySet()) {
            List<String> filtered = new ArrayList<>();
            String prev = null;
            for (Tuple regionRow : entry.getValue()) {
                String regionName = getRegionName(regionRow);
                if (!regionName.equals(prev)) {
                    filtered.add(regionName);
                    prev = regionName;
                }
            }
            processedMap.put(entry.getKey(), filtered);
        }
        return processedMap;
    }

    private String getRegionName(Tuple tuple) {
        String sdName = tuple.get(1, String.class);
        String sggName = tuple.get(2, String.class);

        String regionName = provinceNames.contains(sdName) ? sggName : sdName;
        regionName = regionName.substring(0, threeCharCityNames.contains(sggName) ? 3 : 2);
        return regionName;
    }

    public Slice<Schedule> searchSchedule(SearchScheduleCommand command, Member requester) {
        QSchedule schedule = QSchedule.schedule;

        List<Schedule> schedules = jpaQueryFactory
                .selectFrom(schedule)
                .where(
                        schedule.owner.id.eq(requester.getId()),
                        offset(command.lastCreatedAt(), command.lastEndDate(), command.sortKey()),
                        endAfterOrEqualThan(command.start()),
                        endBeforeOrEqualThan(command.end()),
                        isActive()
                )
                .orderBy(command.sortKey().getOrder())
                .limit(command.size() + 1)
                .fetch();

        return new SliceImpl<>(schedules, Pageable.unpaged(), schedules.size() == command.size() + 1);
    }

    private BooleanExpression offset(LocalDateTime lastCreatedAt, LocalDate lastEndDate, ScheduleSort sortKey) {
        if (lastEndDate == null || lastCreatedAt == null) {
            return null;
        }

        return sortKey.getIsAsc()
                ? ascCursor(lastEndDate, lastCreatedAt)
                : descCursor(lastEndDate, lastCreatedAt);
    }

    private BooleanExpression endAfterOrEqualThan(LocalDate startFilter) {
        QSchedule qSchedule = QSchedule.schedule;
        return startFilter == null ? null : qSchedule.endDate.goe(startFilter);
    }

    private BooleanExpression endBeforeOrEqualThan(LocalDate endFilter) {
        QSchedule qSchedule = QSchedule.schedule;
        return endFilter == null ? null : qSchedule.endDate.loe(endFilter);
    }

    private BooleanExpression isActive() {
        QSchedule schedule = QSchedule.schedule;
        return schedule.isDeleted.isFalse();
    }

    private BooleanExpression ascCursor(LocalDate lastEndDate, LocalDateTime lastCreatedAt) {
        QSchedule qSchedule = QSchedule.schedule;
        return qSchedule.endDate.gt(lastEndDate)
                .or(qSchedule.endDate.eq(lastEndDate).and(qSchedule.createdAt.gt(lastCreatedAt)));
    }

    private BooleanExpression descCursor(LocalDate lastEndDate, LocalDateTime lastCreatedAt) {
        QSchedule qSchedule = QSchedule.schedule;
        return qSchedule.endDate.lt(lastEndDate)
                .or(qSchedule.endDate.eq(lastEndDate).and(qSchedule.createdAt.lt(lastCreatedAt)));
    }
}
