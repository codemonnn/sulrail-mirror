package com.codemon.sulrail.train.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.TrainErrorCode;
import com.codemon.sulrail.train.application.result.TrainRouteResult;
import com.codemon.sulrail.train.presentation.response.TrainApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class TrainApiClient {
    private final RestTemplate trainApiRestTemplate;
    private final ObjectMapper objectMapper;

    @Value("${external.api.train-url}")
    private String trainApiUrl;

    @Value("${external.api.key}")
    private String serviceKey;

    public TrainRouteResult getTrainSchedule(String depPlaceCode, String arrPlaceCode, String depDate, int pageNo) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(trainApiUrl)
                .queryParam("serviceKey", serviceKey)
                .queryParam("depPlaceId", depPlaceCode)
                .queryParam("arrPlaceId", arrPlaceCode)
                .queryParam("depPlandTime", depDate)
                .queryParam("_type", "json")
                .queryParam("numOfRows", 20)
                .queryParam("pageNo", pageNo);

        URI uri = builder.build(true).toUri();

        ResponseEntity<String> response = trainApiRestTemplate.getForEntity(uri, String.class);
        String bodyString = response.getBody();

        try {
            TrainApiResponse apiResponse = objectMapper.readValue(bodyString, TrainApiResponse.class);

            List<TrainRouteResult.Route> routes = List.of();
            int totalCount = 0, page = 0, rows = 0;

            if (apiResponse != null &&
                    apiResponse.getResponse() != null &&
                    apiResponse.getResponse().getBody() != null &&
                    apiResponse.getResponse().getBody().getItems() != null &&
                    apiResponse.getResponse().getBody().getItems().getItem() != null
            ) {
                routes = apiResponse.getResponse().getBody().getItems().getItem().stream()
                        .map(TrainRouteResult.Route::from)
                        .toList();
                TrainApiResponse.Body body = apiResponse.getResponse().getBody();
                totalCount = body.getTotalCount();
                page = body.getPageNo();
                rows = body.getNumOfRows();
            }

            return TrainRouteResult.of(routes, totalCount, page, rows);

        } catch (Exception e) {

            return TrainRouteResult.of(List.of(), 0, 0, 0);
        }
    }
}