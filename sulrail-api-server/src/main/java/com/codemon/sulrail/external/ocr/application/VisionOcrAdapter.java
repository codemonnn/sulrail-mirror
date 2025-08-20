package com.codemon.sulrail.external.ocr.application;

import com.codemon.sulrail.feature.place.application.OcrPort;
import com.codemon.sulrail.feature.place.domain.OcrFailReason;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.DeadlineExceededException;

import com.google.cloud.vision.v1.AnnotateImageRequest;
import com.google.cloud.vision.v1.AnnotateImageResponse;
import com.google.cloud.vision.v1.BatchAnnotateImagesRequest;
import com.google.cloud.vision.v1.BatchAnnotateImagesResponse;
import com.google.cloud.vision.v1.Feature;
import com.google.cloud.vision.v1.Image;
import com.google.cloud.vision.v1.ImageAnnotatorClient;
import com.google.protobuf.ByteString;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.threeten.bp.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class VisionOcrAdapter implements OcrPort {
    private final ImageAnnotatorClient imageAnnotatorClient;

    @Override
    public Result extractText(byte[] bytes, String contentType, Duration timeout) {
        if (bytes == null || bytes.length == 0) {
            return new Failure(OcrFailReason.NO_RECEIPT, "empty file");
        }

        try {
            ByteString imgBytes = ByteString.copyFrom(bytes);
            Image img = Image.newBuilder().setContent(imgBytes).build();

            Feature feat = Feature.newBuilder()
                    .setType(Feature.Type.TEXT_DETECTION)
                    .build();

            AnnotateImageRequest req = AnnotateImageRequest.newBuilder()
                    .setImage(img)
                    .addFeatures(feat)
                    .build();

            BatchAnnotateImagesRequest batch = BatchAnnotateImagesRequest.newBuilder()
                    .addRequests(req)
                    .build();

            ApiCallContext ctx = GrpcCallContext.createDefault()
                    .withTimeout(timeout != null ? timeout : Duration.ofSeconds(10));

            BatchAnnotateImagesResponse resp =
                    imageAnnotatorClient.batchAnnotateImagesCallable().call(batch, ctx);

            if (resp.getResponsesCount() == 0) {
                log.warn("Vision response empty");
                return new Failure(OcrFailReason.OCR_ERROR, "vision response empty");
            }

            AnnotateImageResponse r = resp.getResponses(0);
            if (r.hasError()) {
                log.warn("Vision error: code={}, msg={}", r.getError().getCode(), r.getError().getMessage());
                return new Failure(OcrFailReason.OCR_ERROR, "vision error: " + r.getError().getMessage());
            }

            String text = "";
            if (r.hasFullTextAnnotation()) {
                text = r.getFullTextAnnotation().getText();
            } else if (r.getTextAnnotationsCount() > 0) {
                text = r.getTextAnnotations(0).getDescription(); // fallback
            }

            if (text == null || text.isBlank()) {
                return new Failure(OcrFailReason.OCR_ERROR, "no text recognized");
            }

            return new Success(text);

        } catch (DeadlineExceededException e) {
            log.warn("Vision timeout", e);
            return new Failure(OcrFailReason.TIMEOUT, "vision timeout");
        } catch (Exception e) {
            log.warn("Vision call failed", e);
            return new Failure(OcrFailReason.OCR_ERROR, e.getMessage());
        }
    }
}
