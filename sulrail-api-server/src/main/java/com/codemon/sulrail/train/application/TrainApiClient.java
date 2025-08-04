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

    public TrainApiResponse getTrainSchedule(String depPlaceId, String arrPlaceId, String depPlandTime, int pageNo) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(trainApiUrl)
                .queryParam("serviceKey", serviceKey)
                .queryParam("depPlaceId", depPlaceId)
                .queryParam("arrPlaceId", arrPlaceId)
                .queryParam("depPlandTime", depPlandTime)
                .queryParam("_type", "json")
                .queryParam("numOfRows", 20)
                .queryParam("pageNo", pageNo);

        URI uri = builder.build(true).toUri();
        System.out.println("[API URI] = " + uri.toString());

        ResponseEntity<TrainApiResponse> response = trainApiRestTemplate.getForEntity(uri, TrainApiResponse.class);
        return response.getBody();
    }
}
