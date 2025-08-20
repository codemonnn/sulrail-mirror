package com.codemon.sulrail.mate.application.command;

import java.util.List;

public record CreateMateReviewCommand(
        Long mateRecruitmentId,
        List<MateReview> mateReview
) {
    public record MateReview(
            Long revieweeId,
            Short rating,
            String content
    ) { }
}
