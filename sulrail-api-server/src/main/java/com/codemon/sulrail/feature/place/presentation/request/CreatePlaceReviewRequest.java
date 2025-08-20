package com.codemon.sulrail.feature.place.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.feature.place.application.command.CreatePlaceReviewCommand;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record CreatePlaceReviewRequest(
        @NotNull(message = "스케줄 ID는 필수입니다")
        Long scheduleId,
        MultipartFile receiptImage,
        List<MultipartFile> images,
        @NotNull(message = "별점은 필수 입력값입니다")
        Short rating,
        String content
) {
        public CreatePlaceReviewRequest {
                if (images != null && images.size() > 5) {
                        throw new SulrailException(PlaceErrorCode.BAD_REQUEST_TOO_MANY_IMAGES);
                }
        }

        public CreatePlaceReviewCommand toCommand(Long placeId){
                List<MultipartFile> safeImages = (images == null) ? List.of() : images;
                return new CreatePlaceReviewCommand(placeId, scheduleId, receiptImage, images, rating, content);
        }
}
