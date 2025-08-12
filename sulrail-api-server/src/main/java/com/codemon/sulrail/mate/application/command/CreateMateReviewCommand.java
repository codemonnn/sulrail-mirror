package com.codemon.sulrail.mate.application.command;

import java.util.List;

public record CreateMateReviewCommand(
        List<Mate> mate
) {
    public record Mate(
            Long revieweeId,
            Short rating,
            String content
    ) { }
}
