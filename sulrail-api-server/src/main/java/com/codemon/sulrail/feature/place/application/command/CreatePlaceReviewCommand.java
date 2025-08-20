package com.codemon.sulrail.feature.place.application.command;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record CreatePlaceReviewCommand(
        Long placeId,
        Long scheduleId,
        MultipartFile receiptImage,
        List<MultipartFile> images,
        Short rating,
        String content
) {
}
