package com.codemon.sulrail.feature.mate.persistence.po;

import com.codemon.sulrail.feature.mate.domain.MateRecruitment;

public record MateRecruitmentPo(
        MateRecruitment mateRecruitment,
        Boolean isBookmarked
) {
}
