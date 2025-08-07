package com.codemon.sulrail.place.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceReviewErrorCode;
import com.codemon.sulrail.place.application.command.CreatePlaceReviewCommand;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record CreatePlaceReviewRequest(
        MultipartFile receiptImage,
        List<MultipartFile> images,
        @NotNull(message = "별점은 필수 입력값입니다.")
        Short rating,
        String content
) {
        public CreatePlaceReviewRequest {
                if (images != null && images.size() > 5) {
                        throw new SulrailException(PlaceReviewErrorCode.BAD_REQUEST_TOO_MANY_IMAGES);
                }
        }
        public CreatePlaceReviewCommand toCommand(){
                return new CreatePlaceReviewCommand(receiptImage, images, rating, content);
        }
}
