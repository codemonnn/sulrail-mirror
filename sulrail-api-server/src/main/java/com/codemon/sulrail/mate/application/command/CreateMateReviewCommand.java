package com.codemon.sulrail.mate.application.command;

import com.codemon.sulrail.mate.domain.MateReview;

import java.util.List;

public record CreateMateReviewCommand(
        List<MateReview> mateReview
) {
    public record MateReview(
            Long revieweeId,
            Short rating,
            String content
    ) { }
}
