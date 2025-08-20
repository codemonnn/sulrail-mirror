package com.codemon.sulrail.feature.mate.presentation.request;

import com.codemon.sulrail.feature.mate.application.command.CreateMateReviewCommand;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateMateReviewRequest(
        @NotNull(message = "동행 ID는 필수입니다")
        Long mateRecruitmentId,
        @NotNull(message = "리뷰 목록은 필수입니다")
        @Size(min = 1, message = "최소 한 명 이상의 평가 대상이 필요합니다")
        List<MateReview> mateReview
) {
    public static record MateReview(
        @NotNull(message = "리뷰 대상자 ID는 필수입니다")
        Long userId,
        @NotNull(message = "리뷰 별점은 필수 입니다")
        @Min(value=1, message = "별점은 1이상이어야 합니다")
        @Max(value=3, message = "별점은 3이하여야 합니다")
        Integer rating,
        String comment

    ){

    }

    public CreateMateReviewCommand toCommand() {
        return new CreateMateReviewCommand(
                this.mateRecruitmentId,
                mateReview.stream()
                        .map(m -> new CreateMateReviewCommand.MateReview(
                                m.userId(),
                                m.rating().shortValue(),
                                m.comment()
                        ))
                        .toList()
        );
    }
}
