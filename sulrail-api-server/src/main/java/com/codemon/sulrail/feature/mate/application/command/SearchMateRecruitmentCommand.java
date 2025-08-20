package com.codemon.sulrail.feature.mate.application.command;

import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.application.option.MateRecruitmentSort;
import com.codemon.sulrail.feature.mate.domain.MateStyle;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record SearchMateRecruitmentCommand(
        LocalDate start,
        LocalDate end,
        List<String> regionCodes,
        GenderFilter genderFilter,
        Short minimumAge,
        Short maximumAge,
        Integer minimumBudget,
        Integer maximumBudget,
        List<MateStyle> styles,
        Boolean isBookmark,
        MateRecruitmentSort sortKey,
        LocalDateTime lastCreatedAt,
        LocalDateTime lastDeadline,
        Short lastLeftSeat,
        Integer size
) {
    public SearchMateRecruitmentCommand(LocalDate start, LocalDate end, List<String> regionCodes, GenderFilter genderFilter, Short minimumAge, Short maximumAge,
                                        Integer minimumBudget, Integer maximumBudget, List<MateStyle> styles, Boolean isBookmark,
                                        MateRecruitmentSort sortKey, LocalDateTime lastCreatedAt, LocalDateTime lastDeadline, Short lastLeftSeat, Integer size) {
        this.start = start;
        this.end = end == null ? null : end.plusDays(1);
        this.regionCodes = regionCodes;
        this.genderFilter = genderFilter;
        this.minimumAge = minimumAge;
        this.maximumAge = maximumAge;
        this.minimumBudget = minimumBudget;
        this.maximumBudget = maximumBudget;
        this.styles = styles;
        this.isBookmark = isBookmark;
        this.sortKey = sortKey == null ? MateRecruitmentSort.DEADLINE_ASC : sortKey;
        this.lastCreatedAt = lastCreatedAt;
        this.lastLeftSeat = lastLeftSeat;
        this.lastDeadline = lastDeadline;
        this.size = size == null ? 8 : size;
    }
}
