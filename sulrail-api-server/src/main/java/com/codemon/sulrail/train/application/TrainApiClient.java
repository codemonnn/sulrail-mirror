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
        System.out.println("최종 호출 URI = " + uri);

        ResponseEntity<String> response = trainApiRestTemplate.getForEntity(uri, String.class);
        String bodyString = response.getBody();

        try {

            ObjectMapper objectMapper = new ObjectMapper();
            TrainApiResponse apiResponse = objectMapper.readValue(bodyString, TrainApiResponse.class);

            if (apiResponse == null ||
                    apiResponse.getResponse() == null ||
                    apiResponse.getResponse().getBody() == null ||
                    apiResponse.getResponse().getBody().getItems() == null ||
                    apiResponse.getResponse().getBody().getItems().getItem() == null ||
                    apiResponse.getResponse().getBody().getItems().getItem().isEmpty()) {
                throw new SulrailException(TrainErrorCode.NOT_FOUND_ROUTE);
            }

            TrainApiResponse.Body body = apiResponse.getResponse().getBody();
            List<TrainRouteResult.Route> routes = body.getItems().getItem().stream()
                    .map(TrainRouteResult.Route::from)
                    .toList();

            return TrainRouteResult.of(routes, body.getTotalCount(), body.getPageNo(), body.getNumOfRows());

        } catch (Exception e) {

            throw new SulrailException(TrainErrorCode.NOT_FOUND_ROUTE);
        }
    }
}
