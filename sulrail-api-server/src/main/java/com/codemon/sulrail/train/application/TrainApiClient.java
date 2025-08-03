package com.codemon.sulrail.train.application;

import com.codemon.sulrail.train.presentation.response.TrainApiResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class TrainApiClient {

    private final RestTemplate trainApiRestTemplate;

    @Value("${external.api.train-url}")
    private String trainApiUrl;

    @Value("${external.api.key}")
    private String serviceKey;

    public String getTrainSchedule(String depPlaceCode, String arrPlaceCode, String depPlandTime) {
        try {
            // 1. URL 조립
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(trainApiUrl)
                    .queryParam("serviceKey", serviceKey)
                    .queryParam("depPlaceCode", depPlaceCode)
                    .queryParam("arrPlaceCode", arrPlaceCode)
                    .queryParam("depPlandTime", depPlandTime)
                    .queryParam("_type", "xml");

            URI uri = builder.build(true).toUri(); // true: 인코딩 적용

            // 2. 최종 URI 로그로 남김!
            log.info("[TAGO] 최종 호출 URI: {}", uri);

            // 3. API 호출 및 응답 로그
            ResponseEntity<String> response = trainApiRestTemplate.getForEntity(uri, String.class);
            log.info("[TAGO] Raw XML Response: {}", response.getBody());
            return response.getBody();

        } catch (Exception e) {
            log.error("[TAGO] Exception during Train API call. Returning empty string.", e);
            return ""; // Return empty string on error
        }
    }
}
