package com.codemon.sulrail.mate.persistence.po;

import com.codemon.sulrail.mate.domain.MateRecruitment;

public record MateRecruitmentPo(
        MateRecruitment mateRecruitment,
        Boolean isBookmarked
) {
}
