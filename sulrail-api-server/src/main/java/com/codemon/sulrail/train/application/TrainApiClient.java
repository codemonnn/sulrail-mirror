package com.codemon.sulrail.train.application;

import com.codemon.sulrail.train.application.result.TrainRouteResult;
import com.codemon.sulrail.train.presentation.response.TrainApiResponse;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Component
public class TrainApiClient {
    private final RestTemplate trainApiRestTemplate;

    @Value("${external.api.train-url}")
    private String trainApiUrl;

    @Value("${external.api.key}")
    private String serviceKey;

    public TrainApiClient(RestTemplate trainApiRestTemplate) {
        this.trainApiRestTemplate = trainApiRestTemplate;
    }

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
        System.out.println("최종 호출 URI = " + uri.toString());
        ResponseEntity<TrainApiResponse> response = trainApiRestTemplate.getForEntity(uri, TrainApiResponse.class);
        TrainApiResponse apiResponse = response.getBody();

        TrainApiResponse.Body body = apiResponse.getResponse().getBody();

        List<TrainRouteResult.Route> routes = (body.getItems() != null)
                ? body.getItems().getItem().stream().map(TrainRouteResult.Route::from).toList()
                : List.of();

        return TrainRouteResult.of(routes, body.getTotalCount(), body.getPageNo(), body.getNumOfRows());
    }
}
