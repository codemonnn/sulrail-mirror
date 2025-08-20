package com.codemon.sulrail.feature.mate.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.feature.mate.application.command.SearchMateRecruitmentCommand;
import com.codemon.sulrail.feature.mate.application.option.MateRecruitmentSort;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateStyle;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SearchMateRecruitmentRequest(
        LocalDate start,
        LocalDate end,
        List<String> regionCodes,
        GenderFilter gender,
        Short minAge,
        Short maxAge,
        Integer minBudget,
        Integer maxBudget,
        List<MateStyle> styles,
        Boolean isBookmark,
        MateRecruitmentSort sortKey,
        LocalDateTime lastCreatedAt,
        LocalDateTime lastDeadline,
        Short lastLeftSeat,
        Integer size
) {
    public SearchMateRecruitmentRequest {
        if (start != null && end != null && start.isAfter(end)) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_BUDGET_ORDER);
        }

        if (minAge != null && maxAge != null && minAge > maxAge) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_AGE_ORDER);
        }

        if (minBudget != null && maxBudget != null && minBudget > maxBudget) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_BUDGET_ORDER);
        }
    }

    public SearchMateRecruitmentCommand toCommand() {
        return SearchMateRecruitmentCommand.builder()
                .start(start)
                .end(end)
                .regionCodes(regionCodes)
                .genderFilter(gender)
                .minimumAge(minAge)
                .maximumAge(maxAge)
                .minimumBudget(minBudget)
                .maximumBudget(maxBudget)
                .styles(styles)
                .isBookmark(isBookmark)
                .sortKey(sortKey)
                .lastCreatedAt(lastCreatedAt)
                .lastDeadline(lastDeadline)
                .lastLeftSeat(lastLeftSeat)
                .size(size)
                .build();
    }
}
