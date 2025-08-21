package com.codemon.sulrail.feature.mate.persistence;

import com.codemon.sulrail.feature.mate.application.command.SearchMateRecruitmentCommand;
import com.codemon.sulrail.feature.mate.application.option.MateRecruitmentSort;
import com.codemon.sulrail.feature.mate.persistence.po.MateRecruitmentPo;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateStyle;
import com.codemon.sulrail.feature.mate.domain.QBookmark;
import com.codemon.sulrail.feature.mate.domain.QMateRecruitment;
import com.codemon.sulrail.feature.member.domain.Gender;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.place.domain.QPlace;
import com.codemon.sulrail.feature.region.domain.QRegion;
import com.codemon.sulrail.feature.schedule.domain.QPlacePlan;
import com.codemon.sulrail.feature.schedule.domain.QPlan;
import com.codemon.sulrail.feature.schedule.domain.QSchedule;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.TimeTemplate;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Repository
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class MateQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public Slice<MateRecruitmentPo> searchMateRecruitment(SearchMateRecruitmentCommand command, Member requester) {
        QMateRecruitment mateRecruitment = QMateRecruitment.mateRecruitment;
        QPlan startPlan = new QPlan("start");
        QPlan endPlan = new QPlan("end");
        QPlan targetPlan = new QPlan("target");
        QPlacePlan placePlan = QPlacePlan.placePlan;
        QSchedule schedule = QSchedule.schedule;
        QPlace place = QPlace.place;
        QRegion region = QRegion.region;
        QBookmark bookmark = QBookmark.bookmark;

        List<MateRecruitmentPo> result = jpaQueryFactory
                .select(Projections.constructor(
                        MateRecruitmentPo.class,
                        mateRecruitment,
                        bookmark.id.isNotNull().as("isBookmarked"))
                )
                .from(mateRecruitment)
                .distinct()
                .join(mateRecruitment.startPlan, startPlan).fetchJoin()
                .join(mateRecruitment.endPlan, endPlan).fetchJoin()
                .join(startPlan.schedule, schedule)
                .join(targetPlan).on(targetPlan.schedule.eq(schedule))
                .join(placePlan).on(placePlan.id.eq(targetPlan.id))
                .join(place).on(place.eq(placePlan.place))
                .join(region).on(region.eq(place.region))
                .leftJoin(bookmark).on(bookmark.id.mateRecruitmentId.eq(mateRecruitment.id).and(bookmark.id.memberId.eq(requester.getId())))
                .where(
                        offset(command.lastCreatedAt(), command.lastDeadline(), command.lastLeftSeat(), command.sortKey()),
                        filterDeleted(),
                        filterGender(requester.getGender()),
                        filterAge(requester.getAge()),
                        startAfterOrEqualThan(command.start()),
                        endBeforeOrEqualThan(command.end()),
                        minimumAgeBiggerOrEqualThan(command.minimumAge()),
                        maximumAgeSmallerOrEqualThan(command.maximumAge()),
                        genderEqual(command.genderFilter()),
                        styleIn(command.styles()),
                        filterBookmark(command.isBookmark(), requester),
                        targetPlanBetween(startPlan, endPlan, targetPlan),
                        regionStartWith(region, command.regionCodes())
                )
                .orderBy(command.sortKey().getOrder())
                .limit(command.size() + 1)
                .fetch();

        boolean hasNext = result.size() > command.size() + 1;
        if (hasNext) {
            result.removeLast();
        }

        return new SliceImpl<>(result, Pageable.unpaged(), hasNext);
    }

    // 커서 기반 페이지네이션을 위한 오프셋
    private BooleanExpression offset(LocalDateTime lastCreatedAt, LocalDateTime lastDeadline, Short lastLeftSeat, MateRecruitmentSort sortKey) {
        if (lastCreatedAt == null) {
            return null;
        }

        QMateRecruitment qMateRecruitment = QMateRecruitment.mateRecruitment;

        if (sortKey == MateRecruitmentSort.DEADLINE_ASC || sortKey == MateRecruitmentSort.DEADLINE_DESC) {
            if (lastDeadline == null) {
                return null;
            }

            QPlan startPlan = qMateRecruitment.startPlan;

            TimeTemplate<LocalTime> startTime = Expressions
                    .timeTemplate(LocalTime.class, "COALESCE({0}, {1})", startPlan.startTime, "00:00:00");

            return sortKey.getIsAsc()
                    ? (startPlan.date.gt(lastDeadline.toLocalDate())
                        .or(startPlan.date.eq(lastDeadline.toLocalDate()).and(startTime.goe(lastDeadline.toLocalTime()))))
                        .and(qMateRecruitment.createdAt.after(lastCreatedAt))
                    : (startPlan.date.loe(lastDeadline.toLocalDate())
                        .or(startPlan.date.eq(lastDeadline.toLocalDate()).and(startTime.loe(lastDeadline.toLocalTime()))))
                        .and(qMateRecruitment.createdAt.before(lastCreatedAt));
        }

        if (sortKey == MateRecruitmentSort.LEFT_SEAT_ASC || sortKey == MateRecruitmentSort.LEFT_SEAT_DESC) {
            if (lastLeftSeat == null) {
                return null;
            }

            return sortKey.getIsAsc()
                    ? qMateRecruitment.leftSeat.goe(lastLeftSeat).and(qMateRecruitment.createdAt.after(lastCreatedAt))
                    : qMateRecruitment.leftSeat.loe(lastLeftSeat).and(qMateRecruitment.createdAt.before(lastCreatedAt));
        }

        return null;
    }

    private BooleanExpression filterGender(Gender requesterGender) {
        BooleanExpression any = QMateRecruitment.mateRecruitment.genderFilter.eq(GenderFilter.ANY);

        if (requesterGender == Gender.MALE) {
            return QMateRecruitment.mateRecruitment.genderFilter.eq(GenderFilter.MALE).or(any);
        }
        if (requesterGender == Gender.FEMALE) {
            return QMateRecruitment.mateRecruitment.genderFilter.eq(GenderFilter.FEMALE).or(any);
        }

        return null;
    }

    private BooleanExpression filterDeleted() {
        return QMateRecruitment.mateRecruitment.isDeleted.isFalse();
    }

    private BooleanExpression filterAge(Integer requesterAge) {
        return QMateRecruitment.mateRecruitment.minimumAgeFilter.loe(requesterAge)
                .and(QMateRecruitment.mateRecruitment.maximumAgeFilter.goe(requesterAge));
    }

    private BooleanExpression startAfterOrEqualThan(LocalDate startFilter) {
        return startFilter == null ? null : QMateRecruitment.mateRecruitment.startPlan.date.goe(startFilter);
    }

    private BooleanExpression endBeforeOrEqualThan(LocalDate endFilter) {
        return endFilter == null ? null : QMateRecruitment.mateRecruitment.endPlan.date.loe(endFilter);
    }

    private BooleanExpression minimumAgeBiggerOrEqualThan(Short lowerBound) {
        return lowerBound == null ? null :
                QMateRecruitment.mateRecruitment.minimumAgeFilter.goe(lowerBound);
    }

    private BooleanExpression maximumAgeSmallerOrEqualThan(Short upperBound) {
        return upperBound == null ? null :
                QMateRecruitment.mateRecruitment.maximumAgeFilter.loe(upperBound);
    }

    private BooleanExpression genderEqual(GenderFilter genderFilter) {
        return genderFilter == null ? null : QMateRecruitment.mateRecruitment.genderFilter.eq(genderFilter);
    }

    private BooleanExpression styleIn(List<MateStyle> styles) {
        return styles == null || styles.isEmpty() ? null : QMateRecruitment.mateRecruitment.style.in(styles);
    }

    private BooleanExpression filterBookmark(Boolean isBookmark, Member requester) {
        return !Boolean.TRUE.equals(isBookmark)
                ? null
                : QBookmark.bookmark.id.memberId.eq(requester.getId())
                        .and(QBookmark.bookmark.id.mateRecruitmentId.eq(QMateRecruitment.mateRecruitment.id));
    }

    private BooleanExpression targetPlanBetween(QPlan start, QPlan end, QPlan target) {
        BooleanExpression isNotDeleted = target.isDeleted.isFalse();

        // start와 end가 같은 날인 경우
        BooleanExpression sameDateCheck = target.date.eq(start.date).and(target.sequence.between(start.sequence, end.sequence));
        BooleanExpression sameDate = start.date.eq(end.date).and(sameDateCheck);

        // start와 end가 다른 날인 경우
        BooleanExpression differentDateCheck = target.date.eq(start.date).and(target.sequence.goe(start.sequence))
                .or(target.date.gt(start.date).and(target.date.lt(end.date)))
                .or(target.date.eq(end.date).and(target.sequence.loe(end.sequence)));
        BooleanExpression differentDate = start.date.lt(end.date).and(differentDateCheck);

        return isNotDeleted.and(sameDate.or(differentDate));
    }

    private BooleanExpression regionStartWith(QRegion region, List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return null;
        }

        BooleanExpression result = null;
        for (String prefix : codes) {
            BooleanExpression expr = region.code.startsWith(prefix);
            result = (result == null) ? expr : result.or(expr);
        }
        return result;
    }
}
